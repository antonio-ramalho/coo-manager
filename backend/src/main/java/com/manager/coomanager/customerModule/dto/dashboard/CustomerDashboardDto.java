package com.manager.coomanager.customerModule.dto.dashboard;

import java.util.List;

public record CustomerDashboardDto(
        Long totalClients,
        Long activeClients,
        Double retentionRate,
        Double repurchaseRate,
        Long churnRiskCount,
        List<RfvClusterSummaryDto> rfvClusters,
        List<ClientRfvDto> clients
) {}
