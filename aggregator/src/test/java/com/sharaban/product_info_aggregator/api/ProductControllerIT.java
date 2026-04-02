package com.sharaban.product_info_aggregator.api;

import com.sharaban.product_info_aggregator.client.AvailabilityClient;
import com.sharaban.product_info_aggregator.client.CatalogClient;
import com.sharaban.product_info_aggregator.client.CustomerClient;
import com.sharaban.product_info_aggregator.client.PricingClient;
import com.sharaban.product_info_aggregator.client.dto.AvailabilityResponse;
import com.sharaban.product_info_aggregator.client.dto.CatalogResponse;
import com.sharaban.product_info_aggregator.client.dto.CustomerResponse;
import com.sharaban.product_info_aggregator.client.dto.PricingResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogClient catalogClient;
    @MockitoBean
    private PricingClient pricingClient;
    @MockitoBean
    private AvailabilityClient availabilityClient;
    @MockitoBean
    private CustomerClient customerClient;

    @Test
    void shouldReturnAggregatedProductHappyPath() throws Exception {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenReturn(new CatalogResponse("PART-001", "Afdichtingsset", "Beschrijving",
                        "Hydraulics", Map.of("material", "NBR"), List.of("https://example.com/img.jpg")));
        when(pricingClient.fetch("PART-001", "nl-NL", null))
                .thenReturn(new PricingResponse("PART-001", new BigDecimal("149.99"), "EUR",
                        BigDecimal.ZERO, new BigDecimal("149.99")));
        when(availabilityClient.fetch("PART-001", "nl-NL"))
                .thenReturn(new AvailabilityResponse("PART-001", 42, "Amsterdam", "2026-04-03"));

        mockMvc.perform(get("/api/v1/products/PART-001")
                        .param("market", "nl-NL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("PART-001"))
                .andExpect(jsonPath("$.market").value("nl-NL"))
                .andExpect(jsonPath("$.catalog.name").value("Afdichtingsset"))
                .andExpect(jsonPath("$.pricing.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.pricing.finalPrice").value(149.99))
                .andExpect(jsonPath("$.availability.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.availability.stockLevel").value(42))
                .andExpect(jsonPath("$.customer.applied").value(false));
    }

    @Test
    void shouldReturnDegradedResponseWhenPricingFails() throws Exception {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenReturn(new CatalogResponse("PART-001", "Afdichtingsset", "Beschrijving",
                        "Hydraulics", Map.of(), List.of()));
        when(pricingClient.fetch("PART-001", "nl-NL", null))
                .thenThrow(new RuntimeException("Connection refused"));
        when(availabilityClient.fetch("PART-001", "nl-NL"))
                .thenReturn(new AvailabilityResponse("PART-001", 42, "Amsterdam", "2026-04-03"));

        mockMvc.perform(get("/api/v1/products/PART-001")
                        .param("market", "nl-NL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.catalog.name").value("Afdichtingsset"))
                .andExpect(jsonPath("$.pricing.status").value("UNAVAILABLE"))
                .andExpect(jsonPath("$.availability.status").value("AVAILABLE"));
    }

    @Test
    void shouldReturn502WhenCatalogFails() throws Exception {
        when(catalogClient.fetch("PART-001", "nl-NL"))
                .thenThrow(new RuntimeException("Service down"));

        mockMvc.perform(get("/api/v1/products/PART-001")
                        .param("market", "nl-NL"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("Bad Gateway"));
    }

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {
        when(catalogClient.fetch("UNKNOWN", "nl-NL"))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND, "Not Found", null, null, null));

        mockMvc.perform(get("/api/v1/products/UNKNOWN")
                        .param("market", "nl-NL"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product not found: UNKNOWN"));
    }

    @Test
    void shouldReturn400WhenMarketMissing() throws Exception {
        mockMvc.perform(get("/api/v1/products/PART-001"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnCustomerResponseWithCustomerId() throws Exception {
        when(catalogClient.fetch("PART-001", "de-DE"))
                .thenReturn(new CatalogResponse("PART-001", "Dichtungssatz", "Beschreibung",
                        "Hydraulics", Map.of(), List.of()));
        when(pricingClient.fetch("PART-001", "de-DE", "CUST-001"))
                .thenReturn(new PricingResponse("PART-001", new BigDecimal("149.99"), "EUR",
                        new BigDecimal("22.50"), new BigDecimal("127.49")));
        when(availabilityClient.fetch("PART-001", "de-DE"))
                .thenReturn(new AvailabilityResponse("PART-001", 42, "Amsterdam", "2026-04-03"));
        when(customerClient.fetch("CUST-001", "de-DE"))
                .thenReturn(new CustomerResponse("CUST-001", "PREMIUM",
                        Map.of("preferred_warehouse", "Amsterdam")));

        mockMvc.perform(get("/api/v1/products/PART-001")
                        .param("market", "de-DE")
                        .param("customerId", "CUST-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer.applied").value(true))
                .andExpect(jsonPath("$.customer.customerSegment").value("PREMIUM"))
                .andExpect(jsonPath("$.pricing.customerDiscount").value(22.50));
    }
}
