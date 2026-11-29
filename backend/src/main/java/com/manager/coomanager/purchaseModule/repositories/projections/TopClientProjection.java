package com.manager.coomanager.purchaseModule.repositories.projections;

public interface TopClientProjection {
    Long getClientId();

    String getClientName();

    Double getTotalPurchased();

    Long getOrdersCount();
}
