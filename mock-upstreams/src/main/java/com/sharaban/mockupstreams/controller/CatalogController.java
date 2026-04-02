package com.sharaban.mockupstreams.controller;

import com.sharaban.mockupstreams.data.MockDataStore;
import com.sharaban.mockupstreams.dto.CatalogResponse;
import com.sharaban.mockupstreams.simulation.UpstreamBehaviorSimulator;
import com.sharaban.mockupstreams.simulation.UpstreamProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final MockDataStore dataStore;
    private final UpstreamBehaviorSimulator simulator;
    private final UpstreamProperties properties;

    @GetMapping("/{productId}")
    public ResponseEntity<CatalogResponse> getCatalog(@PathVariable String productId,
                                                      @RequestParam String market) {

        simulator.simulate("catalog", properties.getCatalog());

        CatalogResponse response = dataStore.getCatalog(productId, market);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }
}
