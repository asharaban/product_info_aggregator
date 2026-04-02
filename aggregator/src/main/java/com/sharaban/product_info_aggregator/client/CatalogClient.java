package com.sharaban.product_info_aggregator.client;

import com.sharaban.product_info_aggregator.client.dto.CatalogResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogClient {

    @Autowired
    @Qualifier("catalogRestClient")
    private RestClient restClient;

    public CatalogResponse fetch(String productId, String market) {
        log.debug("Fetching catalog for product={}, market={}", productId, market);
        return restClient.get()
                .uri("/{productId}?market={market}", productId, market)
                .retrieve()
                .body(CatalogResponse.class);
    }
}
