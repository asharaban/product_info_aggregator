package com.sharaban.mockupstreams.simulation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Component
public class UpstreamBehaviorSimulator {

    /**
     * Simulates realistic upstream behavior: artificial latency with +-20% jitter,
     * plus random failures based on the configured reliability percentage.
     */
    public void simulate(String serviceName, UpstreamProperties.ServiceConfig config) {
        ThreadLocalRandom random = ThreadLocalRandom.current();

        long jitter = (long) (config.getLatencyMs() * 0.2 * (random.nextDouble() * 2 - 1));
        long actualLatency = Math.max(0, config.getLatencyMs() + jitter);

        try {
            Thread.sleep(actualLatency);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted during latency simulation", e);
        }

        if (random.nextDouble() * 100 >= config.getReliabilityPercent()) {
            log.warn("{} simulating failure (reliability={}%)", serviceName, config.getReliabilityPercent());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    serviceName + " is temporarily unavailable");
        }

        log.debug("{} responded successfully in ~{}ms", serviceName, actualLatency);
    }
}
