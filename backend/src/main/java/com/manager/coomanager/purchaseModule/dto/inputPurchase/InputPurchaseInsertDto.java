package com.manager.coomanager.purchaseModule.dto.inputPurchase;

import com.manager.coomanager.purchaseModule.dto.inputPurchaseItem.InputPurchaseItemInsertDto;
import com.manager.coomanager.purchaseModule.enums.PaymentCondition;
import com.manager.coomanager.purchaseModule.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record InputPurchaseInsertDto(
        @NotNull(message = "O cliente é obrigatório.")
        Long farmerId,

        @NotEmpty(message = "A venda deve conter pelo menos um item.")
        @Valid
        List<InputPurchaseItemInsertDto> items,

        PaymentMethod paymentMethod,
        PaymentCondition paymentCondition,
        Integer installmentCount,
        LocalDate firstDueDate,
        Integer intervalDays,
        Boolean immediatePayment
) {
    public InputPurchaseInsertDto(Long farmerId, List<InputPurchaseItemInsertDto> items) {
        this(farmerId, items, PaymentMethod.CASH, PaymentCondition.IN_CASH, 1, null, 30, false);
    }
}
