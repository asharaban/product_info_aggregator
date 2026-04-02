package com.sharaban.mockupstreams;

import com.sharaban.mockupstreams.simulation.UpstreamProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(UpstreamProperties.class)
public class MockUpstreamsApplication {

    public static void main(String[] args) {
        SpringApplication.run(MockUpstreamsApplication.class, args);
    }
}
