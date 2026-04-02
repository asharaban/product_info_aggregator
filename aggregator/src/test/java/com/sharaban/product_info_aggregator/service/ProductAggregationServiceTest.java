package com.sharaban.product_info_aggregator.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductAggregationServiceTest {

    @Mock
    private CatalogClient catalogClient;
    @Mock
    private PricingClient pricingClient;
    @Mock
    private AvailabilityClient availabilityClient;
    @Mock
    private CustomerClient customerClient;

    private ProductAggregationService service;

    @BeforeEach
    void setUp() {
        UpstreamConfig config = new UpstreamConfig(
                new UpstreamConfig.ServiceConfig("http://localhost:8081/api/catalog", 2000),
                new UpstreamConfig.ServiceConfig("http://localhost:8081/api/pricing", 2000),
                new UpstreamConfig.ServiceConfig("http://localhost:8081/api/availability", 2000),
                new UpstreamConfig.ServiceConfig("http://localhost:8081/api/customer", 2000)
        );
        Executor executor = Executors.newVirtualThreadPerTaskExecutor();
        service = new ProductAggregationService(
                catalogClient, pricingClient, availabilityClient, customerClient, config, executor);
    }

    @Test
    void shouldReturnFullResponseWhenAllServicesAvailable() {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenReturn(catalogResponse());
        when(pricingClient.fetch("PART-001", "nl-NL", null))
                .thenReturn(pricingResponse());
        when(availabilityClient.fetch("PART-001", "nl-NL"))
                .thenReturn(availabilityResponse());

        var result = service.aggregate("PART-001", "nl-NL", null);

        assertThat(result.getProductId()).isEqualTo("PART-001");
        assertThat(result.getMarket()).isEqualTo("nl-NL");
        assertThat(result.getCatalog().getName()).isEqualTo("Test Product");
        assertThat(result.getPricing().getStatus()).isEqualTo("AVAILABLE");
        assertThat(result.getPricing().getFinalPrice()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(result.getAvailability().getStatus()).isEqualTo("AVAILABLE");
        assertThat(result.getAvailability().getStockLevel()).isEqualTo(10);
        assertThat(result.getCustomer().isApplied()).isFalse();
    }

    @Test
    void shouldReturnCustomerResponseWithCustomerId() {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenReturn(catalogResponse());
        when(pricingClient.fetch("PART-001", "nl-NL", "CUST-001"))
                .thenReturn(new PricingResponse("PART-001", new BigDecimal("100.00"), "EUR",
                        new BigDecimal("15.00"), new BigDecimal("85.00")));
        when(availabilityClient.fetch("PART-001", "nl-NL"))
                .thenReturn(availabilityResponse());
        when(customerClient.fetch("CUST-001", "nl-NL"))
                .thenReturn(new CustomerResponse("CUST-001", "PREMIUM",
                        Map.of("preferred_warehouse", "Amsterdam")));

        var result = service.aggregate("PART-001", "nl-NL", "CUST-001");

        assertThat(result.getCustomer().isApplied()).isTrue();
        assertThat(result.getCustomer().getCustomerSegment()).isEqualTo("PREMIUM");
        assertThat(result.getPricing().getCustomerDiscount()).isEqualByComparingTo(new BigDecimal("15.00"));
    }

    @Test
    void shouldReturnDegradedPricingWhenPricingServiceFails() {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenReturn(catalogResponse());
        when(pricingClient.fetch("PART-001", "nl-NL", null))
                .thenThrow(new RuntimeException("Connection refused"));
        when(availabilityClient.fetch("PART-001", "nl-NL"))
                .thenReturn(availabilityResponse());

        var result = service.aggregate("PART-001", "nl-NL", null);

        assertThat(result.getCatalog().getName()).isEqualTo("Test Product");
        assertThat(result.getPricing().getStatus()).isEqualTo("UNAVAILABLE");
        assertThat(result.getPricing().getBasePrice()).isNull();
        assertThat(result.getAvailability().getStatus()).isEqualTo("AVAILABLE");
    }

    @Test
    void shouldReturnUnknownAvailabilityWhenAvailabilityServiceFails() {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenReturn(catalogResponse());
        when(pricingClient.fetch("PART-001", "nl-NL", null))
                .thenReturn(pricingResponse());
        when(availabilityClient.fetch("PART-001", "nl-NL"))
                .thenThrow(new RuntimeException("Timeout"));

        var result = service.aggregate("PART-001", "nl-NL", null);

        assertThat(result.getPricing().getStatus()).isEqualTo("AVAILABLE");
        assertThat(result.getAvailability().getStatus()).isEqualTo("UNKNOWN");
        assertThat(result.getAvailability().getStockLevel()).isNull();
    }

    @Test
    void shouldFailEntireRequestWhenCatalogServiceFails() {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenThrow(new RuntimeException("Service down"));

        assertThatThrownBy(() -> service.aggregate("PART-001", "nl-NL", null))
                .isInstanceOf(UpstreamUnavailableException.class)
                .hasMessageContaining("Catalog service unavailable");
    }

    @Test
    void shouldReturn404WhenCatalogReturnsNotFound() {
        when(catalogClient.fetch("UNKNOWN", "nl-NL"))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        assertThatThrownBy(() -> service.aggregate("UNKNOWN", "nl-NL", null))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("UNKNOWN");
    }

    @Test
    void shouldHandleAllOptionalServicesFailing() {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenReturn(catalogResponse());
        when(pricingClient.fetch("PART-001", "nl-NL", "CUST-001"))
                .thenThrow(new RuntimeException("Pricing down"));
        when(availabilityClient.fetch("PART-001", "nl-NL"))
                .thenThrow(new RuntimeException("Availability down"));
        when(customerClient.fetch("CUST-001", "nl-NL"))
                .thenThrow(new RuntimeException("Customer down"));

        var result = service.aggregate("PART-001", "nl-NL", "CUST-001");

        assertThat(result.getCatalog().getName()).isEqualTo("Test Product");
        assertThat(result.getPricing().getStatus()).isEqualTo("UNAVAILABLE");
        assertThat(result.getAvailability().getStatus()).isEqualTo("UNKNOWN");
        assertThat(result.getCustomer().isApplied()).isFalse();
    }

    private CatalogResponse catalogResponse() {
        return new CatalogResponse("PART-001", "Test Product", "Test description",
                "TestCategory", Map.of("key", "value"), List.of("https://example.com/img.jpg"));
    }

    private PricingResponse pricingResponse() {
        return new PricingResponse("PART-001", new BigDecimal("100.00"), "EUR",
                BigDecimal.ZERO, new BigDecimal("100.00"));
    }

    private AvailabilityResponse availabilityResponse() {
        return new AvailabilityResponse("PART-001", 10, "Amsterdam", "2026-04-03");
    }
}
