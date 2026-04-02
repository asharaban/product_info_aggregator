package com.sharaban.product_info_aggregator.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSection {

    private boolean applied;
    private String customerSegment;
    private Map<String, String> preferences;
}
