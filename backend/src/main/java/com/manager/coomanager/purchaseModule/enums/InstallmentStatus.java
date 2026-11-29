package com.manager.coomanager.purchaseModule.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum InstallmentStatus {
    PENDING("Pendente"),
    PAID("Paga"),
    OVERDUE("Vencida"),
    CANCELED("Cancelada");

    private final String description;
}
