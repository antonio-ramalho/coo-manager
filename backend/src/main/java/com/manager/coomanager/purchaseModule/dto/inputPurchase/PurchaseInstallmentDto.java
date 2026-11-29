package com.manager.coomanager.purchaseModule.dto.inputPurchase;

import com.manager.coomanager.purchaseModule.entities.PurchaseInstallment;
import java.time.LocalDate;

public record PurchaseInstallmentDto(
        Long id,
        Integer installmentNumber,
        LocalDate dueDate,
        LocalDate paymentDate,
        Double value,
        String status,
        String statusDescription
) {
    public PurchaseInstallmentDto(PurchaseInstallment entity) {
        this(
                entity.getId(),
                entity.getInstallmentNumber(),
                entity.getDueDate(),
                entity.getPaymentDate(),
                entity.getValue() != null && entity.getValue().getValue() != null
                        ? entity.getValue().getValue().doubleValue()
                        : 0.0,
                entity.getStatus() != null ? entity.getStatus().name() : "",
                entity.getStatus() != null ? entity.getStatus().getDescription() : ""
        );
    }
}
