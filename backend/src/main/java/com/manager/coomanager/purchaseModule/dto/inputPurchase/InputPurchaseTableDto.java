package com.manager.coomanager.purchaseModule.dto.inputPurchase;

import com.manager.coomanager.purchaseModule.entities.InputPurchase;
import java.time.LocalDate;

/**
 * DTO para alimentação da listagem de vendas na tabela densa.
 */
public record InputPurchaseTableDto(
        Long id,
        String uuid,
        String clientName,
        LocalDate purchaseDate,
        Double totalValue,
        String paymentStatus,
        String paymentStatusDescription,
        String paymentMethod,
        String paymentMethodDescription,
        String paymentCondition,
        String paymentConditionDescription,
        int installmentCount
) {
    public InputPurchaseTableDto(InputPurchase entity) {
        this(
                entity.getId(),
                entity.getUuid() != null ? entity.getUuid().toString() : null,
                entity.getPerson() != null ? entity.getPerson().getLegalName() : "Não informado",
                entity.getEmissionDate() != null ? entity.getEmissionDate().toLocalDate() : null,
                entity.getTotalValue() != null && entity.getTotalValue().getValue() != null
                        ? entity.getTotalValue().getValue().doubleValue()
                        : 0.0,
                entity.getStatus() != null ? entity.getStatus().name() : "",
                entity.getStatus() != null ? entity.getStatus().getDescription() : "",
                entity.getPaymentMethod() != null ? entity.getPaymentMethod().name() : "",
                entity.getPaymentMethod() != null ? entity.getPaymentMethod().getDescription() : "",
                entity.getPaymentCondition() != null ? entity.getPaymentCondition().name() : "",
                entity.getPaymentCondition() != null ? entity.getPaymentCondition().getDescription() : "",
                entity.getInstallments() != null ? entity.getInstallments().size() : 1
        );
    }
}
