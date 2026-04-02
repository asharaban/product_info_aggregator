package com.sharaban.product_info_aggregator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class AsyncConfig {

    @Bean("aggregationExecutor")
    public Executor aggregationExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
