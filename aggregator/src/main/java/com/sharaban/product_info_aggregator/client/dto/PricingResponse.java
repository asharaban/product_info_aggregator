package com.sharaban.product_info_aggregator.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PricingResponse {

    private String productId;
    private BigDecimal basePrice;
    private String currency;
    private BigDecimal customerDiscount;
    private BigDecimal finalPrice;
}
