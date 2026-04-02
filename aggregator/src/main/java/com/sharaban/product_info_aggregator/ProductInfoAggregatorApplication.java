package com.sharaban.product_info_aggregator;

import com.sharaban.product_info_aggregator.config.UpstreamConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(UpstreamConfig.class)
public class ProductInfoAggregatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductInfoAggregatorApplication.class, args);
    }
}
