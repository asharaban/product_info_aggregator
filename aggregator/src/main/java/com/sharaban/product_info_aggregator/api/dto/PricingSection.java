package com.sharaban.product_info_aggregator.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PricingSection {

    private String status;
    private BigDecimal basePrice;
    private String currency;
    private BigDecimal customerDiscount;
    private BigDecimal finalPrice;

    public static PricingSection unavailable() {
        return new PricingSection("UNAVAILABLE", null, null, null, null);
    }
}
