package com.sharaban.product_info_aggregator.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ConfigurationProperties(prefix = "upstream")
public class UpstreamConfig {

    private ServiceConfig catalog;
    private ServiceConfig pricing;
    private ServiceConfig availability;
    private ServiceConfig customer;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceConfig {

        private String baseUrl;
        private int timeoutMs;
    }
}
