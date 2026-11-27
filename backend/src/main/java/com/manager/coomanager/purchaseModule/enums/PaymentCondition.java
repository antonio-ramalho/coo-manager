package com.manager.coomanager.purchaseModule.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentCondition {
    IN_CASH("À Vista"),
    INSTALLMENT("A Prazo / Parcelado");

    private final String description;
}
