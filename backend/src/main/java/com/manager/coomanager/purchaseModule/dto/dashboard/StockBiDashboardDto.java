package com.manager.coomanager.purchaseModule.dto.dashboard;

import java.util.List;

public record StockBiDashboardDto(
        Double turnoverRate,
        Long coverageDays,
        Double lossRate,
        Double grossMargin,
        Double gmroi,
        Double defaultRate,
        Double totalStockValue,
        Double totalLossValue,
        List<StockLossDetailDto> topLossBatches
) {}
