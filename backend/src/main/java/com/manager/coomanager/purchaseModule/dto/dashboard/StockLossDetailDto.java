package com.manager.coomanager.purchaseModule.dto.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO que detalha perdas financeiras por lote vencido ou avariado no painel de BI de Estoque.
 */
public record StockLossDetailDto(
        Long batchId,
        String batchCode,
        String productName,
        Double lossQuantity,
        BigDecimal costPrice,
        BigDecimal totalLossValue,
        String reason,
        LocalDate expirationDate
) {}
