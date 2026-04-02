package com.sharaban.mockupstreams.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {

    private String productId;
    private int stockLevel;
    private String warehouseLocation;
    private String expectedDelivery;
}
