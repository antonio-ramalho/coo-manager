package com.manager.coomanager.purchaseModule.dto.inputPurchase;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefundPurchaseDto(
        @NotBlank(message = "A justificativa do estorno é obrigatória.")
        @Size(min = 10, max = 500, message = "A justificativa deve conter entre 10 e 500 caracteres explicando o motivo da devolução.")
        String reason
) {}
