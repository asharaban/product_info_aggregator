package com.sharaban.product_info_aggregator.client.dto;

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
