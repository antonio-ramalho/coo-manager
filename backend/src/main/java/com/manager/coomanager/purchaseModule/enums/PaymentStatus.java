package com.manager.coomanager.purchaseModule.enums;

import com.manager.coomanager.shared.domain.exceptions.DomainException;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentStatus {
    PAID("Pago"),
    PARTIALLY_PAID("Parcialmente Pago"),
    CANCELED("Cancelado"),
    COMPLETED("Vencido"),
    PENDING("Pendente"),
    REFUNDED("Estornado");

    private final String description;

    public boolean canBeModified() {
        return this == PENDING || this == PARTIALLY_PAID;
    }

    public void validateCanModify() {
        if (!canBeModified()) {
            throw new DomainException(
                    "Não é possível alterar uma venda que já foi totalmente liquidada, cancelada ou estornada.");
        }
    }

    public boolean canTransitionTo(PaymentStatus nextStatus) {
        if (this == PENDING) {
            return nextStatus == PARTIALLY_PAID || nextStatus == PAID || nextStatus == CANCELED
                    || nextStatus == COMPLETED;
        }
        if (this == PARTIALLY_PAID) {
            return nextStatus == PAID || nextStatus == CANCELED || nextStatus == REFUNDED;
        }
        if (this == PAID) {
            return nextStatus == REFUNDED;
        }
        return false;
    }

    public void validateCanTransitionTo(PaymentStatus nextStatus) {
        if (!canTransitionTo(nextStatus)) {
            throw new DomainException(String.format("Transição de status inválida de %s para %s.", this.description,
                    nextStatus.getDescription()));
        }
    }
}
