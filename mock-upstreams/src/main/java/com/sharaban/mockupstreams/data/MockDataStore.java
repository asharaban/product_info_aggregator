package com.sharaban.mockupstreams.data;

import com.sharaban.mockupstreams.dto.AvailabilityResponse;
import com.sharaban.mockupstreams.dto.CatalogResponse;
import com.sharaban.mockupstreams.dto.CustomerResponse;
import com.sharaban.mockupstreams.dto.PricingResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class MockDataStore {

    @Data
    @AllArgsConstructor
    private static class LocalizedProduct {
        private String name;
        private String description;
    }

    @Data
    @AllArgsConstructor
    private static class ProductInfo {
        private String category;
        private Map<String, String> specs;
        private List<String> imageUrls;
        private Map<String, LocalizedProduct> localizations;
    }

    @Data
    @AllArgsConstructor
    private static class CustomerProfile {
        private String segment;
        private double discountPercent;
        private Map<String, Map<String, String>> marketPreferences;
    }

    @Data
    @AllArgsConstructor
    private static class StockInfo {
        private int stockLevel;
        private String warehouse;
        private int deliveryDays;
    }

    private final Map<String, ProductInfo> products = new HashMap<>();
    private final Map<String, BigDecimal> basePrices = new HashMap<>();
    private final Map<String, String> currencyByMarket = Map.of(
            "nl-NL", "EUR", "de-DE", "EUR", "pl-PL", "PLN");
    private final Map<String, CustomerProfile> customers = new HashMap<>();
    private final Map<String, StockInfo> stockInfo = new HashMap<>();

    public MockDataStore() {
        initProducts();
        initPricing();
        initCustomers();
        initAvailability();
    }

    private void initProducts() {
        products.put("PART-001", new ProductInfo("Hydraulics",
                Map.of("material", "NBR/Steel", "diameter", "50mm", "pressure_rating", "250 bar"),
                List.of("https://example.com/images/part-001-1.jpg", "https://example.com/images/part-001-2.jpg"),
                Map.of(
                        "nl-NL", new LocalizedProduct("Hydraulische Cilinder Afdichtingsset",
                                "Hoogwaardige afdichtingsset voor hydraulische cilinders, geschikt voor zware toepassingen in de landbouw."),
                        "de-DE", new LocalizedProduct("Hydraulikzylinder-Dichtungssatz",
                                "Hochwertiger Dichtungssatz für Hydraulikzylinder, geeignet für schwere landwirtschaftliche Anwendungen."),
                        "pl-PL", new LocalizedProduct("Zestaw Uszczelek Cylindra Hydraulicznego",
                                "Wysokiej jakości zestaw uszczelek do cylindrów hydraulicznych, odpowiedni do ciężkich zastosowań rolniczych.")
                )));

        products.put("PART-002", new ProductInfo("Filtration",
                Map.of("type", "Paper/Polyurethane", "length", "300mm", "filtration_grade", "10 micron"),
                List.of("https://example.com/images/part-002-1.jpg"),
                Map.of(
                        "nl-NL", new LocalizedProduct("Luchtfilterelement",
                                "Vervangend luchtfilterelement voor tractoren en maaidorsers."),
                        "de-DE", new LocalizedProduct("Luftfilterelement",
                                "Ersatz-Luftfilterelement für Traktoren und Mähdrescher."),
                        "pl-PL", new LocalizedProduct("Element Filtra Powietrza",
                                "Zamienny element filtra powietrza do ciągników i kombajnów.")
                )));

        products.put("PART-003", new ProductInfo("Braking",
                Map.of("material", "Cast Iron", "diameter", "330mm", "bolt_pattern", "6x140"),
                List.of("https://example.com/images/part-003-1.jpg", "https://example.com/images/part-003-2.jpg"),
                Map.of(
                        "nl-NL", new LocalizedProduct("Remschijf Assemblage",
                                "Complete remschijf assemblage voor landbouwmachines en aanhangwagens."),
                        "de-DE", new LocalizedProduct("Bremsscheiben-Baugruppe",
                                "Komplette Bremsscheiben-Baugruppe für Landmaschinen und Anhänger."),
                        "pl-PL", new LocalizedProduct("Zespół Tarczy Hamulcowej",
                                "Kompletny zespół tarczy hamulcowej do maszyn rolniczych i przyczep.")
                )));
    }

    private void initPricing() {
        basePrices.put("PART-001:nl-NL", new BigDecimal("149.99"));
        basePrices.put("PART-001:de-DE", new BigDecimal("149.99"));
        basePrices.put("PART-002:nl-NL", new BigDecimal("34.99"));
        basePrices.put("PART-002:de-DE", new BigDecimal("34.99"));
        basePrices.put("PART-003:nl-NL", new BigDecimal("89.99"));
        basePrices.put("PART-003:de-DE", new BigDecimal("89.99"));
        basePrices.put("PART-001:pl-PL", new BigDecimal("679.99"));
        basePrices.put("PART-002:pl-PL", new BigDecimal("159.99"));
        basePrices.put("PART-003:pl-PL", new BigDecimal("409.99"));
    }

    private void initCustomers() {
        customers.put("CUST-001", new CustomerProfile("PREMIUM", 15.0, Map.of(
                "nl-NL", Map.of("preferred_warehouse", "Amsterdam", "communication_language", "nl"),
                "de-DE", Map.of("preferred_warehouse", "Berlin", "communication_language", "de"),
                "pl-PL", Map.of("preferred_warehouse", "Warsaw", "communication_language", "en")
        )));
        customers.put("CUST-002", new CustomerProfile("STANDARD", 5.0, Map.of(
                "nl-NL", Map.of("preferred_warehouse", "Amsterdam", "communication_language", "nl"),
                "de-DE", Map.of("preferred_warehouse", "Berlin", "communication_language", "de"),
                "pl-PL", Map.of("preferred_warehouse", "Warsaw", "communication_language", "pl")
        )));
    }

    private void initAvailability() {
        stockInfo.put("PART-001:nl-NL", new StockInfo(42, "Amsterdam", 2));
        stockInfo.put("PART-001:de-DE", new StockInfo(35, "Berlin", 3));
        stockInfo.put("PART-001:pl-PL", new StockInfo(18, "Warsaw", 4));
        stockInfo.put("PART-002:nl-NL", new StockInfo(150, "Amsterdam", 1));
        stockInfo.put("PART-002:de-DE", new StockInfo(120, "Berlin", 2));
        stockInfo.put("PART-002:pl-PL", new StockInfo(80, "Warsaw", 3));
        stockInfo.put("PART-003:nl-NL", new StockInfo(5, "Amsterdam", 3));
        stockInfo.put("PART-003:de-DE", new StockInfo(0, "Berlin", 7));
        stockInfo.put("PART-003:pl-PL", new StockInfo(12, "Warsaw", 5));
    }

    public CatalogResponse getCatalog(String productId, String market) {
        ProductInfo info = products.get(productId);
        if (info == null) return null;

        LocalizedProduct localized = info.getLocalizations().get(market);
        if (localized == null) {
            localized = info.getLocalizations().values().iterator().next();
        }
        return new CatalogResponse(productId, localized.getName(), localized.getDescription(),
                info.getCategory(), info.getSpecs(), info.getImageUrls());
    }

    public PricingResponse getPricing(String productId, String market, String customerId) {
        String key = productId + ":" + market;
        BigDecimal basePrice = basePrices.get(key);
        if (basePrice == null) return null;

        String currency = currencyByMarket.getOrDefault(market, "EUR");
        BigDecimal discount = BigDecimal.ZERO;

        if (customerId != null) {
            CustomerProfile customer = customers.get(customerId);
            if (customer != null) {
                discount = basePrice.multiply(BigDecimal.valueOf(customer.getDiscountPercent()))
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            }
        }

        BigDecimal finalPrice = basePrice.subtract(discount);
        return new PricingResponse(productId, basePrice, currency, discount, finalPrice);
    }

    public AvailabilityResponse getAvailability(String productId, String market) {
        String key = productId + ":" + market;
        StockInfo info = stockInfo.get(key);
        if (info == null) return null;

        String delivery = LocalDate.now().plusDays(info.getDeliveryDays()).toString();
        return new AvailabilityResponse(productId, info.getStockLevel(), info.getWarehouse(), delivery);
    }

    public CustomerResponse getCustomer(String customerId, String market) {
        CustomerProfile profile = customers.get(customerId);
        if (profile == null) return null;

        Map<String, String> preferences = profile.getMarketPreferences().get(market);
        if (preferences == null) {
            preferences = profile.getMarketPreferences().values().iterator().next();
        }
        return new CustomerResponse(customerId, profile.getSegment(), preferences);
    }
}
