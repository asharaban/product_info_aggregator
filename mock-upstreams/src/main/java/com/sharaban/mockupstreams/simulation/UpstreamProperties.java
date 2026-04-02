package com.sharaban.mockupstreams.simulation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ConfigurationProperties(prefix = "mock.upstream")
public class UpstreamProperties {

    private ServiceConfig catalog;
    private ServiceConfig pricing;
    private ServiceConfig availability;
    private ServiceConfig customer;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceConfig {

        private long latencyMs;
        private double reliabilityPercent;
    }
}
