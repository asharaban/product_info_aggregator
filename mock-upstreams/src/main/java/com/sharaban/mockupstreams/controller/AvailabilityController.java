package com.sharaban.mockupstreams.controller;

import com.sharaban.mockupstreams.data.MockDataStore;
import com.sharaban.mockupstreams.dto.AvailabilityResponse;
import com.sharaban.mockupstreams.simulation.UpstreamBehaviorSimulator;
import com.sharaban.mockupstreams.simulation.UpstreamProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final MockDataStore dataStore;
    private final UpstreamBehaviorSimulator simulator;
    private final UpstreamProperties properties;

    @GetMapping("/{productId}")
    public ResponseEntity<AvailabilityResponse> getAvailability(@PathVariable String productId,
                                                                @RequestParam String market) {

        simulator.simulate("availability", properties.getAvailability());

        AvailabilityResponse response = dataStore.getAvailability(productId, market);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }
}
