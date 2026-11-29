package com.manager.coomanager.purchaseModule.dto.inputPurchase;

import java.util.List;

public record InstallmentAlertDto(
        List<PurchaseInstallmentAlertItemDto> upcomingInstallments,
        List<PurchaseInstallmentAlertItemDto> overdueInstallments,
        Double upcomingTotalValue,
        Double overdueTotalValue,
        int upcomingCount,
        int overdueCount
) {}
