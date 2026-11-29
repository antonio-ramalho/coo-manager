package com.manager.coomanager.customerModule.dto.dashboard;

public record RfvClusterSummaryDto(
        String cluster,
        String label,
        Long count,
        Double percentage,
        Double totalRevenue
) {}
