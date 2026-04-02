package com.sharaban.product_info_aggregator.service;

import com.sharaban.product_info_aggregator.api.dto.*;
import com.sharaban.product_info_aggregator.client.AvailabilityClient;
import com.sharaban.product_info_aggregator.client.CatalogClient;
import com.sharaban.product_info_aggregator.client.CustomerClient;
import com.sharaban.product_info_aggregator.client.PricingClient;
import com.sharaban.product_info_aggregator.client.dto.AvailabilityResponse;
import com.sharaban.product_info_aggregator.client.dto.CatalogResponse;
import com.sharaban.product_info_aggregator.client.dto.CustomerResponse;
import com.sharaban.product_info_aggregator.client.dto.PricingResponse;
import com.sharaban.product_info_aggregator.config.UpstreamConfig;
import com.sharaban.product_info_aggregator.exception.ProductNotFoundException;
import com.sharaban.product_info_aggregator.exception.UpstreamUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductAggregationService {

    private final CatalogClient catalogClient;
    private final PricingClient pricingClient;
    private final AvailabilityClient availabilityClient;
    private final CustomerClient customerClient;
    private final UpstreamConfig upstreamConfig;

    @Qualifier("aggregationExecutor")
    private final Executor executor;

    public AggregatedProductResponse aggregate(String productId, String market, String customerId) {
        log.info("Aggregating product info: productId={}, market={}, customerId={}", productId, market, customerId);

        CompletableFuture<CatalogResponse> catalogFuture = fetchRequired(
                () -> catalogClient.fetch(productId, market),
                upstreamConfig.getCatalog().getTimeoutMs());

        CompletableFuture<PricingResponse> pricingFuture = fetchOptional(
                () -> pricingClient.fetch(productId, market, customerId),
                upstreamConfig.getPricing().getTimeoutMs(),
                "Pricing unavailable for product=" + productId);

        CompletableFuture<AvailabilityResponse> availabilityFuture = fetchOptional(
                () -> availabilityClient.fetch(productId, market),
                upstreamConfig.getAvailability().getTimeoutMs(),
                "Availability unavailable for product=" + productId);

        boolean customerExists = customerId != null && !customerId.isBlank();
        CompletableFuture<CustomerResponse> customerFuture = customerExists
            ? fetchOptional(
                () -> customerClient.fetch(customerId, market),
                upstreamConfig.getCustomer().getTimeoutMs(),
                "Customer service unavailable for customer=" + customerId)
            : CompletableFuture.completedFuture(null);

        CatalogResponse catalog;
        try {
            catalog = catalogFuture.join();
        } catch (CompletionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof HttpClientErrorException hce
                    && hce.getStatusCode().value() == 404) {
                throw new ProductNotFoundException(productId);
            }
            log.error("Catalog service failed for product={}: {}", productId, cause.getMessage());
            throw new UpstreamUnavailableException("Catalog service unavailable");
        }

        PricingResponse pricing = pricingFuture.join();
        AvailabilityResponse availability = availabilityFuture.join();
        CustomerResponse customer = customerFuture.join();

        log.info("Aggregation complete: productId={}, pricingAvailable={}, availabilityAvailable={}, customer={}",
                productId, pricing != null, availability != null, customer != null);

        return buildResponse(productId, market, catalog, pricing, availability, customer);
    }

    private <T> CompletableFuture<T> fetchRequired(Supplier<T> supplier, long timeoutMs) {
        return CompletableFuture
                .supplyAsync(supplier, executor)
                .orTimeout(timeoutMs, TimeUnit.MILLISECONDS);
    }

    private <T> CompletableFuture<T> fetchOptional(Supplier<T> supplier, long timeoutMs, String warningLogMessage) {
        return CompletableFuture
                .supplyAsync(supplier, executor)
                .orTimeout(timeoutMs, TimeUnit.MILLISECONDS)
                .exceptionally(ex -> {
                    log.warn("{}: {}", warningLogMessage, ex.getMessage());
                    return null;
                });
    }

    private AggregatedProductResponse buildResponse(String productId,
                                                    String market,
                                                    CatalogResponse catalog,
                                                    PricingResponse pricing,
                                                    AvailabilityResponse availability,
                                                    CustomerResponse customer) {
        CatalogSection catalogSection = new CatalogSection(
                catalog.getName(), catalog.getDescription(), catalog.getCategory(),
                catalog.getSpecs(), catalog.getImageUrls());

        PricingSection pricingSection = (pricing != null)
                ? new PricingSection("AVAILABLE", pricing.getBasePrice(), pricing.getCurrency(),
                pricing.getCustomerDiscount(), pricing.getFinalPrice())
                : PricingSection.unavailable();

        AvailabilitySection availabilitySection = (availability != null)
                ? new AvailabilitySection("AVAILABLE", availability.getStockLevel(),
                availability.getWarehouseLocation(), availability.getExpectedDelivery())
                : AvailabilitySection.unknown();

        CustomerSection customerSection = (customer != null)
                ? new CustomerSection(true, customer.getSegment(), customer.getPreferences())
                : new CustomerSection(false, null, null);

        return new AggregatedProductResponse(productId, market, catalogSection, pricingSection,
                availabilitySection, customerSection);
    }
}
