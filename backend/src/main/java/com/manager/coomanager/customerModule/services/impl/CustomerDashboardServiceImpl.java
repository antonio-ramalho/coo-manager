package com.manager.coomanager.customerModule.services.impl;

import com.manager.coomanager.customerModule.dto.dashboard.ClientRfvDto;
import com.manager.coomanager.customerModule.dto.dashboard.CustomerDashboardDto;
import com.manager.coomanager.customerModule.dto.dashboard.RfvClusterSummaryDto;
import com.manager.coomanager.customerModule.repositories.PersonRepository;
import com.manager.coomanager.customerModule.services.interfaces.CustomerDashboardService;
import com.manager.coomanager.infrastructure.multitenancy.TenantContextHolder;
import com.manager.coomanager.purchaseModule.repositories.InputPurchaseRepository;
import com.manager.coomanager.purchaseModule.repositories.projections.ClientPurchaseSummaryProjection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import com.manager.coomanager.shared.domain.enums.Status;

@Service
public class CustomerDashboardServiceImpl implements CustomerDashboardService {

    private final PersonRepository personRepository;
    private final InputPurchaseRepository purchaseRepository;

    public CustomerDashboardServiceImpl(PersonRepository personRepository, InputPurchaseRepository purchaseRepository) {
        this.personRepository = personRepository;
        this.purchaseRepository = purchaseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDashboardDto getDashboard(Integer month, Integer year) {
        Long tenantId = TenantContextHolder.getTenantId();
        long totalClients = personRepository.countByCooperativeId(tenantId);
        long activeClients = personRepository.countByCooperativeIdAndStatus(tenantId, Status.ACTIVE);

        int resolvedYear = (year != null && year >= 2000 && year <= 2100) ? year : LocalDate.now().getYear();
        LocalDate referenceDate;
        LocalDateTime untilDate;

        if (month != null && month >= 1 && month <= 12) {
            java.time.YearMonth ym = java.time.YearMonth.of(resolvedYear, month);
            referenceDate = ym.atEndOfMonth();
            untilDate = ym.atEndOfMonth().atTime(23, 59, 59);
        } else {
            referenceDate = LocalDate.of(resolvedYear, 12, 31);
            untilDate = referenceDate.atTime(23, 59, 59);
        }

        LocalDate today = LocalDate.now();
        if (referenceDate.isAfter(today)) {
            referenceDate = today;
            untilDate = LocalDateTime.now();
        }

        List<ClientPurchaseSummaryProjection> summaries = purchaseRepository.findClientPurchaseSummaries(tenantId,
                untilDate);

        List<ClientRfvDto> clientList = new ArrayList<>();
        Map<String, List<ClientRfvDto>> clusterMap = new HashMap<>();

        clusterMap.put("CHAMPIONS", new ArrayList<>());
        clusterMap.put("LOYAL", new ArrayList<>());
        clusterMap.put("POTENTIAL", new ArrayList<>());
        clusterMap.put("AT_RISK", new ArrayList<>());
        clusterMap.put("INACTIVE", new ArrayList<>());

        long activeCount = 0;
        long repurchaseCount = 0;
        long churnRiskCount = 0;

        for (var s : summaries) {
            LocalDate lastDate = s.getLastPurchaseDate() != null ? s.getLastPurchaseDate().toLocalDate()
                    : referenceDate.minusDays(365);
            long recency = Math.max(0, ChronoUnit.DAYS.between(lastDate, referenceDate));
            long frequency = s.getPurchaseCount() != null ? s.getPurchaseCount() : 0L;
            double monetary = s.getTotalSpent() != null ? s.getTotalSpent() : 0.0;

            if (recency <= 90)
                activeCount++;
            if (frequency >= 2)
                repurchaseCount++;
            if (recency > 60 && recency <= 180)
                churnRiskCount++;

            String cluster;
            String label;

            if (recency <= 30 && frequency >= 5) {
                cluster = "CHAMPIONS";
                label = "Campeões";
            } else if (recency <= 60 && frequency >= 3) {
                cluster = "LOYAL";
                label = "Fiéis";
            } else if (recency <= 60 && frequency < 3) {
                cluster = "POTENTIAL";
                label = "Promissores";
            } else if (recency > 60 && recency <= 180) {
                cluster = "AT_RISK";
                label = "Em Risco";
            } else {
                cluster = "INACTIVE";
                label = "Inativos";
            }

            ClientRfvDto clientDto = new ClientRfvDto(
                    s.getClientId(),
                    s.getClientName() != null ? s.getClientName() : "Cliente sem nome",
                    recency,
                    frequency,
                    round(monetary),
                    cluster,
                    label);

            clientList.add(clientDto);
            clusterMap.get(cluster).add(clientDto);
        }

        // Ordenar clientes por maior valor gasto
        clientList.sort((a, b) -> Double.compare(b.monetary(), a.monetary()));

        double retentionRate = totalClients > 0 ? round(((double) activeCount / totalClients) * 100.0) : 0.0;
        double repurchaseRate = !summaries.isEmpty() ? round(((double) repurchaseCount / summaries.size()) * 100.0)
                : 0.0;

        double totalRevenueAll = clientList.stream().mapToDouble(ClientRfvDto::monetary).sum();

        List<RfvClusterSummaryDto> clusters = new ArrayList<>();
        Map<String, String> labels = Map.of(
                "CHAMPIONS", "Campeões",
                "LOYAL", "Fiéis",
                "POTENTIAL", "Promissores",
                "AT_RISK", "Em Risco",
                "INACTIVE", "Inativos");

        for (String c : List.of("CHAMPIONS", "LOYAL", "POTENTIAL", "AT_RISK", "INACTIVE")) {
            List<ClientRfvDto> inCluster = clusterMap.get(c);
            long count = inCluster.size();
            double pct = !clientList.isEmpty() ? round(((double) count / clientList.size()) * 100.0) : 0.0;
            double rev = round(inCluster.stream().mapToDouble(ClientRfvDto::monetary).sum());

            clusters.add(new RfvClusterSummaryDto(c, labels.get(c), count, pct, rev));
        }

        return new CustomerDashboardDto(
                totalClients,
                activeClients,
                retentionRate,
                repurchaseRate,
                churnRiskCount,
                clusters,
                clientList);
    }

    private double round(double val) {
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
