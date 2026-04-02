package com.sharaban.product_info_aggregator.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AggregatedProductResponse {

    private String productId;
    private String market;
    private CatalogSection catalog;
    private PricingSection pricing;
    private AvailabilitySection availability;
    private CustomerSection customer;
}
