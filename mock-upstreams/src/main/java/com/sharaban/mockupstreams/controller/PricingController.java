package com.sharaban.mockupstreams.controller;

import com.sharaban.mockupstreams.data.MockDataStore;
import com.sharaban.mockupstreams.dto.PricingResponse;
import com.sharaban.mockupstreams.simulation.UpstreamBehaviorSimulator;
import com.sharaban.mockupstreams.simulation.UpstreamProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
public class PricingController {

    private final MockDataStore dataStore;
    private final UpstreamBehaviorSimulator simulator;
    private final UpstreamProperties properties;

    @GetMapping("/{productId}")
    public ResponseEntity<PricingResponse> getPricing(@PathVariable String productId,
                                                      @RequestParam String market,
                                                      @RequestParam(required = false) String customerId) {

        simulator.simulate("pricing", properties.getPricing());

        PricingResponse response = dataStore.getPricing(productId, market, customerId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }
}
