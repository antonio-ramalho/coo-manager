package com.manager.coomanager.purchaseModule.dto.dashboard;

public record TopSellingProductDto(
        Long productId,
        String productName,
        Double totalQuantitySold,
        Double totalRevenue,
        String measureUnit,
        String abcClass
) {
    public TopSellingProductDto(Long productId, String productName, Double totalQuantitySold, String measureUnit) {
        this(productId, productName, totalQuantitySold, 0.0, measureUnit, "A");
    }
}
