package com.manager.coomanager.purchaseModule.dto.inputBatch;

import java.time.LocalDate;

public record InputBatchInsertDto(
        String batchCode,
        Long inputProductId,
        Double quantityValue,
        LocalDate expirationDate,
        Double costPrice
) {
    public InputBatchInsertDto(Long inputProductId, Double quantityValue, LocalDate expirationDate) {
        this(null, inputProductId, quantityValue, expirationDate, null);
    }

    public InputBatchInsertDto(String batchCode, Long inputProductId, Double quantityValue, LocalDate expirationDate) {
        this(batchCode, inputProductId, quantityValue, expirationDate, null);
    }
}
