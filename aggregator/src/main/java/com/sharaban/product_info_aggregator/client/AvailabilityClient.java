package com.sharaban.product_info_aggregator.client;

import com.sharaban.product_info_aggregator.client.dto.AvailabilityResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class AvailabilityClient {

    @Autowired
    @Qualifier("availabilityRestClient")
    private RestClient restClient;

    public AvailabilityResponse fetch(String productId, String market) {
        log.debug("Fetching availability for product={}, market={}", productId, market);
        return restClient.get()
                .uri("/{productId}?market={market}", productId, market)
                .retrieve()
                .body(AvailabilityResponse.class);
    }
}
