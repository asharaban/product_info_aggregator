package com.sharaban.product_info_aggregator.client.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatalogResponse {

    private String productId;
    private String name;
    private String description;
    private String category;
    private Map<String, String> specs;
    private List<String> imageUrls;
}
