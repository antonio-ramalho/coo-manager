package com.manager.coomanager.purchaseModule.dto.inputPurchase;

import java.time.LocalDate;

public record PurchaseInstallmentAlertItemDto(
        Long installmentId,
        Long purchaseId,
        String receiptCode,
        String clientName,
        Integer installmentNumber,
        LocalDate dueDate,
        Double value,
        String status,
        String statusDescription,
        Long daysDifference
) {}
