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

        List<com.manager.coomanager.shared.domain.person.Person> allPersons = personRepository.findAllByCooperativeId(tenantId);
        List<ClientPurchaseSummaryProjection> summaries = purchaseRepository.findClientPurchaseSummaries(tenantId,
                untilDate);

        Map<Long, ClientPurchaseSummaryProjection> summaryMap = new HashMap<>();
        for (var s : summaries) {
            if (s.getClientId() != null) {
                summaryMap.put(s.getClientId(), s);
            }
        }

        List<ClientRfvDto> clientList = new ArrayList<>();
        Map<String, List<ClientRfvDto>> clusterMap = new HashMap<>();

        clusterMap.put("CHAMPIONS", new ArrayList<>());
        clusterMap.put("LOYAL", new ArrayList<>());
        clusterMap.put("POTENTIAL", new ArrayList<>());
        clusterMap.put("AT_RISK", new ArrayList<>());
        clusterMap.put("INACTIVE", new ArrayList<>());

        long activeCount = 0;
        long repurchaseCount = 0;
        long buyersCount = 0;
        long churnRiskCount = 0;

        for (var p : allPersons) {
            Long clientId = p.getId();
            String clientName = p.getLegalName() != null ? p.getLegalName() : "Cliente sem nome";
            Status status = p.getStatus() != null ? p.getStatus() : Status.ACTIVE;

            var s = summaryMap.get(clientId);
            LocalDate lastDate = (s != null && s.getLastPurchaseDate() != null)
                    ? s.getLastPurchaseDate().toLocalDate()
                    : null;

            long recency = lastDate != null
                    ? Math.max(0, ChronoUnit.DAYS.between(lastDate, referenceDate))
                    : -1L;
            long frequency = (s != null && s.getPurchaseCount() != null) ? s.getPurchaseCount() : 0L;
            double monetary = (s != null && s.getTotalSpent() != null) ? s.getTotalSpent() : 0.0;

            if (frequency > 0) {
                buyersCount++;
            }
            if (status == Status.ACTIVE && recency >= 0 && recency <= 90) {
                activeCount++;
            }
            if (frequency >= 2) {
                repurchaseCount++;
            }
            if (status == Status.ACTIVE && recency > 60 && recency <= 180 && frequency >= 1) {
                churnRiskCount++;
            }

            String cluster;
            String label;

            // Se o cliente foi desativado/suspenso no cadastro ou nunca realizou compras
            if (status == Status.INACTIVE || status == Status.SUSPENDED) {
                cluster = "INACTIVE";
                label = "Inativos";
            } else if (lastDate == null) {
                cluster = "INACTIVE";
                label = "Inativos";
            } else if (recency <= 30 && frequency >= 5) {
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
                    clientId,
                    clientName,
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
        double repurchaseRate = buyersCount > 0 ? round(((double) repurchaseCount / buyersCount) * 100.0) : 0.0;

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
