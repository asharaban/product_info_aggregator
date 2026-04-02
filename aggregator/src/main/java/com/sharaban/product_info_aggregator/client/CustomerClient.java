package com.sharaban.product_info_aggregator.client;

import com.sharaban.product_info_aggregator.client.dto.CustomerResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerClient {

    @Autowired
    @Qualifier("customerRestClient")
    private RestClient restClient;

    public CustomerResponse fetch(String customerId, String market) {
        log.debug("Fetching customer data for customer={}, market={}", customerId, market);
        return restClient.get()
                .uri("/{customerId}?market={market}", customerId, market)
                .retrieve()
                .body(CustomerResponse.class);
    }
}
