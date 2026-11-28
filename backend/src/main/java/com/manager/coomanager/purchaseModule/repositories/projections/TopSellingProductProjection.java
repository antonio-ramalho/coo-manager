package com.manager.coomanager.purchaseModule.repositories.projections;

public interface TopSellingProductProjection {
    Long getProductId();

    String getProductName();

    Double getTotalQuantitySold();

    Double getTotalRevenue();

    String getMeasureUnit();
}
