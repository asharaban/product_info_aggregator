package com.sharaban.product_info_aggregator.api;

import com.sharaban.product_info_aggregator.api.dto.AggregatedProductResponse;
import com.sharaban.product_info_aggregator.service.ProductAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductAggregationService aggregationService;

    @GetMapping("/{productId}")
    public AggregatedProductResponse getProduct(@PathVariable String productId,
                                                @RequestParam String market,
                                                @RequestParam(required = false) String customerId) {
        return aggregationService.aggregate(productId, market, customerId);
    }
}
