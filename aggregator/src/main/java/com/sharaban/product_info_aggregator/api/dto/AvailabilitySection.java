package com.sharaban.product_info_aggregator.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySection {

    private String status;
    private Integer stockLevel;
    private String warehouseLocation;
    private String expectedDelivery;

    public static AvailabilitySection unknown() {
        return new AvailabilitySection("UNKNOWN", null, null, null);
    }
}
