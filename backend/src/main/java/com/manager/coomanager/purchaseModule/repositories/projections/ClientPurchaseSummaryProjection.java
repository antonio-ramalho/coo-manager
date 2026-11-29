package com.manager.coomanager.purchaseModule.repositories.projections;

import java.time.LocalDateTime;

public interface ClientPurchaseSummaryProjection {
    Long getClientId();

    String getClientName();

    LocalDateTime getLastPurchaseDate();

    Long getPurchaseCount();

    Double getTotalSpent();
}
