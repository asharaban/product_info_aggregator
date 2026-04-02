package com.sharaban.product_info_aggregator.client;

import com.sharaban.product_info_aggregator.client.dto.PricingResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class PricingClient {

    @Autowired
    @Qualifier("pricingRestClient")
    private RestClient restClient;

    public PricingResponse fetch(String productId, String market, String customerId) {
        log.debug("Fetching pricing for product={}, market={}, customer={}", productId, market, customerId);
        return restClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/{productId}")
                            .queryParam("market", market);
                    if (customerId != null) {
                        uriBuilder.queryParam("customerId", customerId);
                    }
                    return uriBuilder.build(productId);
                })
                .retrieve()
                .body(PricingResponse.class);
    }
}
