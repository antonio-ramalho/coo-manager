package com.manager.coomanager.purchaseModule.dto.dashboard;

import java.util.List;

/**
 * DTO mestre consolidado com métricas gerenciais e de BI para o módulo de vendas.
 */
public record SalesDashboardDto(
        Double totalRevenue,
        Double growthMoM,
        Double growthYoY,
        Double averageTicket,
        Double itemsPerOrder,
        List<MonthlySalesDto> monthlySales,
        List<TopSellingProductDto> topSellingProducts,
        List<TopClientDto> topClients
) {}
