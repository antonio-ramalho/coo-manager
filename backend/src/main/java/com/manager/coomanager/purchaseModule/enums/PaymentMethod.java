package com.manager.coomanager.purchaseModule.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentMethod {
    CASH("Dinheiro"),
    PIX("PIX"),
    BANK_SLIP("Boleto Bancário"),
    CREDIT_CARD("Cartão de Crédito"),
    DEBIT_CARD("Cartão de Débito"),
    BARTER("Desconto em Produção / Safra");

    private final String description;
}
