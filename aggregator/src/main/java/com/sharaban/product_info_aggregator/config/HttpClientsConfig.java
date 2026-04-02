package com.sharaban.product_info_aggregator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class HttpClientsConfig {

    @Bean
    RestClient catalogRestClient(UpstreamConfig config) {
        return createRestClient(config.getCatalog());
    }

    @Bean
    RestClient pricingRestClient(UpstreamConfig config) {
        return createRestClient(config.getPricing());
    }

    @Bean
    RestClient availabilityRestClient(UpstreamConfig config) {
        return createRestClient(config.getAvailability());
    }

    @Bean
    RestClient customerRestClient(UpstreamConfig config) {
        return createRestClient(config.getCustomer());
    }

    private RestClient createRestClient(UpstreamConfig.ServiceConfig service) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(service.getTimeoutMs()));
        factory.setReadTimeout(Duration.ofMillis(service.getTimeoutMs()));
        return RestClient.builder()
                .baseUrl(service.getBaseUrl())
                .requestFactory(factory)
                .build();
    }
}
