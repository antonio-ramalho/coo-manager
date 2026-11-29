package com.manager.coomanager.purchaseModule.dto.inputPurchase;

import java.time.LocalDate;

public record PayInstallmentDto(
        LocalDate paymentDate
) {}
