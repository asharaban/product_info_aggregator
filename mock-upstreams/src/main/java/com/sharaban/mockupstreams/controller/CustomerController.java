package com.sharaban.mockupstreams.controller;

import com.sharaban.mockupstreams.data.MockDataStore;
import com.sharaban.mockupstreams.dto.CustomerResponse;
import com.sharaban.mockupstreams.simulation.UpstreamBehaviorSimulator;
import com.sharaban.mockupstreams.simulation.UpstreamProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final MockDataStore dataStore;
    private final UpstreamBehaviorSimulator simulator;
    private final UpstreamProperties properties;

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable String customerId,
                                                        @RequestParam String market) {

        simulator.simulate("customer", properties.getCustomer());

        CustomerResponse response = dataStore.getCustomer(customerId, market);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }
}
