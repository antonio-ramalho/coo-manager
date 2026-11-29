package com.manager.coomanager.purchaseModule.services.impl;

import com.manager.coomanager.infrastructure.multitenancy.TenantContextHolder;
import com.manager.coomanager.purchaseModule.dto.dashboard.*;
import com.manager.coomanager.purchaseModule.entities.InputBatch;
import com.manager.coomanager.purchaseModule.entities.InputPurchase;
import com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus;
import com.manager.coomanager.purchaseModule.repositories.InputBatchRepository;
import com.manager.coomanager.purchaseModule.repositories.InputPurchaseRepository;
import com.manager.coomanager.purchaseModule.repositories.projections.TopSellingProductProjection;
import com.manager.coomanager.purchaseModule.services.interfaces.InventoryDashboardService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryDashboardServiceImpl implements InventoryDashboardService {

    private final InputBatchRepository batchRepository;

    private final InputPurchaseRepository purchaseRepository;

    private final com.manager.coomanager.purchaseModule.repositories.PurchaseInstallmentRepository installmentRepository;

    public InventoryDashboardServiceImpl(InputBatchRepository batchRepository,
            InputPurchaseRepository purchaseRepository,
            com.manager.coomanager.purchaseModule.repositories.PurchaseInstallmentRepository installmentRepository) {
        this.batchRepository = batchRepository;
        this.purchaseRepository = purchaseRepository;
        this.installmentRepository = installmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryDashboardDto getDashboardSummary() {
        Long tenantId = TenantContextHolder.getTenantId();
        BigDecimal totalStockValue = batchRepository.calculateTotalStockValue(tenantId);
        if (totalStockValue == null) {
            totalStockValue = BigDecimal.ZERO;
        }

        long inStock = batchRepository.countByProductStatus(tenantId, ProductInventoryStatus.IN_STOCK);
        long lowStock = batchRepository.countByProductStatus(tenantId, ProductInventoryStatus.LOW_STOCK);
        long outOfStock = batchRepository.countByProductStatus(tenantId, ProductInventoryStatus.OUT_OF_STOCK);
        long totalProducts = inStock + lowStock + outOfStock;

        StockOccupancyDto occupancy = new StockOccupancyDto(totalProducts, inStock, lowStock, outOfStock);
        List<ExpiringBatchDto> expiring = getExpiringBatches(3);

        return new InventoryDashboardDto(totalStockValue, occupancy, expiring);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpiringBatchDto> getExpiringBatches(int days) {
        Long tenantId = TenantContextHolder.getTenantId();
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);

        List<InputBatch> batches = batchRepository.findExpiringBatches(tenantId, startDate, endDate);

        return batches.stream().map(batch -> {
            LocalDate expDate = batch.getExpirationDate().getValue();
            long daysRemaining = Math.max(0, ChronoUnit.DAYS.between(startDate, expDate));

            return new ExpiringBatchDto(
                    batch.getId(),
                    resolveProductName(batch),
                    expDate,
                    daysRemaining,
                    resolveCurrentQuantity(batch));
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpiredBatchDto> getExpiredBatches(int days) {
        Long tenantId = TenantContextHolder.getTenantId();
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days);

        List<InputBatch> batches = batchRepository.findExpiredBatches(tenantId, startDate, today);

        return batches.stream().map(batch -> {
            LocalDate expDate = batch.getExpirationDate().getValue();
            long daysExpired = Math.max(1, ChronoUnit.DAYS.between(expDate, today));

            return new ExpiredBatchDto(
                    batch.getId(),
                    resolveProductName(batch),
                    expDate,
                    daysExpired,
                    resolveCurrentQuantity(batch));
        }).toList();
    }

    private String resolveProductName(InputBatch batch) {
        return batch.getInputProduct() != null ? batch.getInputProduct().getProductName() : "Produto sem nome";
    }

    private Double resolveCurrentQuantity(InputBatch batch) {
        return batch.getCurrentQuantity() != null ? batch.getCurrentQuantity().getAmount().doubleValue() : 0.0;
    }

    private List<TopSellingProductDto> getAbcCurveProducts(int periodDays) {
        Long tenantId = TenantContextHolder.getTenantId();
        LocalDateTime sinceDate = LocalDateTime.now().minusDays(periodDays);
        List<TopSellingProductProjection> projections = purchaseRepository.findTopSellingProducts(tenantId, sinceDate,
                PageRequest.of(0, 5));

        if (projections != null && !projections.isEmpty()) {
            return projections.stream()
                    .map(p -> new TopSellingProductDto(
                            p.getProductId(),
                            p.getProductName(),
                            p.getTotalQuantitySold(),
                            p.getMeasureUnit()))
                    .toList();
        }

        return List.of();
    }

    private record PeriodRange(
            LocalDateTime start,
            LocalDateTime end,
            boolean isFullYear,
            int resolvedYear,
            int resolvedMonth) {
    }

    private PeriodRange resolvePeriod(Integer month, Integer year) {
        int currentYear = LocalDate.now().getYear();
        int targetYear = (year != null && year >= 2000 && year <= 2100) ? year : currentYear;

        if (month == null || month <= 0 || month > 12) {
            LocalDateTime start = LocalDateTime.of(targetYear, 1, 1, 0, 0, 0);
            LocalDateTime end = LocalDateTime.of(targetYear, 12, 31, 23, 59, 59);
            return new PeriodRange(start, end, true, targetYear, 0);
        } else {
            YearMonth ym = YearMonth.of(targetYear, month);
            LocalDateTime start = ym.atDay(1).atStartOfDay();
            LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);
            return new PeriodRange(start, end, false, targetYear, month);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public SalesDashboardDto getSalesDashboard() {
        return getSalesDashboard(null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public SalesDashboardDto getSalesDashboard(Integer month, Integer year) {
        Long tenantId = TenantContextHolder.getTenantId();
        PeriodRange period = resolvePeriod(month, year);
        LocalDateTime start = period.start();
        LocalDateTime end = period.end();

        double inCashRevenue = purchaseRepository.sumInCashPaidRevenueBetween(tenantId, start, end);
        double installmentsRevenue = installmentRepository.sumPaidInstallmentsBetween(tenantId, start.toLocalDate(),
                end.toLocalDate());
        double totalRevenue = inCashRevenue + installmentsRevenue;

        double growthMoM;
        double growthYoY;
        LocalDateTime prevStart;
        LocalDateTime prevEnd;

        if (period.isFullYear()) {
            LocalDateTime prevYearStart = LocalDateTime.of(period.resolvedYear() - 1, 1, 1, 0, 0, 0);
            LocalDateTime prevYearEnd = LocalDateTime.of(period.resolvedYear() - 1, 12, 31, 23, 59, 59);
            prevStart = prevYearStart;
            prevEnd = prevYearEnd;
            double prevYearRevenue = purchaseRepository.sumInCashPaidRevenueBetween(tenantId, prevYearStart,
                    prevYearEnd)
                    + installmentRepository.sumPaidInstallmentsBetween(tenantId, prevYearStart.toLocalDate(),
                            prevYearEnd.toLocalDate());
            growthMoM = prevYearRevenue > 0 ? ((totalRevenue - prevYearRevenue) / prevYearRevenue) * 100.0 : 0.0;
            growthYoY = growthMoM;
        } else {
            YearMonth target = YearMonth.of(period.resolvedYear(), period.resolvedMonth());

            YearMonth prevMonth = target.minusMonths(1);
            prevStart = prevMonth.atDay(1).atStartOfDay();
            prevEnd = prevMonth.atEndOfMonth().atTime(23, 59, 59);
            double prevRevenue = purchaseRepository.sumInCashPaidRevenueBetween(tenantId, prevStart, prevEnd)
                    + installmentRepository.sumPaidInstallmentsBetween(tenantId, prevStart.toLocalDate(),
                            prevEnd.toLocalDate());
            growthMoM = prevRevenue > 0 ? ((totalRevenue - prevRevenue) / prevRevenue) * 100.0 : 0.0;

            YearMonth yoyMonth = target.minusYears(1);
            LocalDateTime yoyStart = yoyMonth.atDay(1).atStartOfDay();
            LocalDateTime yoyEnd = yoyMonth.atEndOfMonth().atTime(23, 59, 59);
            double yoyRevenue = purchaseRepository.sumInCashPaidRevenueBetween(tenantId, yoyStart, yoyEnd)
                    + installmentRepository.sumPaidInstallmentsBetween(tenantId, yoyStart.toLocalDate(),
                            yoyEnd.toLocalDate());
            growthYoY = yoyRevenue > 0 ? ((totalRevenue - yoyRevenue) / yoyRevenue) * 100.0 : 0.0;
        }

        long ordersCount = purchaseRepository.countOrdersBetween(tenantId, start, end);
        double averageTicket = ordersCount > 0 ? totalRevenue / ordersCount : 0.0;

        double totalItemsQty = purchaseRepository.sumItemsQuantityBetween(tenantId, start, end);
        double itemsPerOrder = ordersCount > 0 ? totalItemsQty / ordersCount : 0.0;

        double prevRevenue = purchaseRepository.sumInCashPaidRevenueBetween(tenantId, prevStart, prevEnd)
                + installmentRepository.sumPaidInstallmentsBetween(tenantId, prevStart.toLocalDate(), prevEnd.toLocalDate());
        long prevOrdersCount = purchaseRepository.countOrdersBetween(tenantId, prevStart, prevEnd);
        double prevAverageTicket = prevOrdersCount > 0 ? prevRevenue / prevOrdersCount : 0.0;
        double ticketMoM = prevAverageTicket > 0 ? ((averageTicket - prevAverageTicket) / prevAverageTicket) * 100.0 : 0.0;

        double prevTotalItemsQty = purchaseRepository.sumItemsQuantityBetween(tenantId, prevStart, prevEnd);
        double prevItemsPerOrder = prevOrdersCount > 0 ? prevTotalItemsQty / prevOrdersCount : 0.0;
        double itemsPerOrderMoM = prevItemsPerOrder > 0 ? ((itemsPerOrder - prevItemsPerOrder) / prevItemsPerOrder) * 100.0 : 0.0;

        LocalDateTime abcSince = period.isFullYear() ? period.start() : period.end().minusDays(90);
        List<MonthlySalesDto> monthlySales = calculateMonthlySales(period);
        List<TopSellingProductDto> topSelling = getAbcCurveProducts(abcSince, period.end());
        List<TopClientDto> topClients = getAbcCurveClients(abcSince, period.end());

        Double overdue = installmentRepository.sumOverdueInstallments(tenantId, LocalDate.now());
        Double totalReceivable = installmentRepository.sumTotalInstallmentsReceivable(tenantId);
        double defaultRate = (totalReceivable != null && totalReceivable > 0 && overdue != null)
                ? (overdue / totalReceivable) * 100.0
                : 0.0;

        Double prevOverdue = installmentRepository.sumOverdueInstallments(tenantId, prevEnd.toLocalDate());
        double prevDefaultRate = (totalReceivable != null && totalReceivable > 0 && prevOverdue != null)
                ? (prevOverdue / totalReceivable) * 100.0
                : 0.0;
        double defaultRateMoM = prevDefaultRate > 0 ? ((defaultRate - prevDefaultRate) / prevDefaultRate) * 100.0 : 0.0;

        return new SalesDashboardDto(
                round(totalRevenue),
                round(growthMoM),
                round(growthYoY),
                round(averageTicket),
                round(ticketMoM),
                round(itemsPerOrder),
                round(itemsPerOrderMoM),
                round(defaultRate),
                round(defaultRateMoM),
                monthlySales,
                topSelling,
                topClients);
    }

    @Override
    @Transactional(readOnly = true)
    public StockBiDashboardDto getStockBiDashboard(Integer month, Integer year) {
        Long tenantId = TenantContextHolder.getTenantId();
        PeriodRange period = resolvePeriod(month, year);
        LocalDateTime start = period.start();
        LocalDateTime end = period.end();

        LocalDate today = LocalDate.now();
        LocalDate cutoffDate = period.end().toLocalDate().isBefore(today) ? period.end().toLocalDate() : today;

        double cmv = batchRepository.calculateCostOfGoodsSoldBetween(tenantId, start, end);
        BigDecimal totalCostStock = batchRepository.calculateTotalCostStockValue(tenantId);
        double costStockVal = totalCostStock != null ? totalCostStock.doubleValue() : 0.0;

        double turnoverRate = costStockVal > 0 ? (cmv / costStockVal) : 0.0;

        Double dailySalesQty = batchRepository.calculateAverageDailySalesQuantity(tenantId, period.end().minusDays(90), period.end());
        BigDecimal physicalQty = batchRepository.calculateTotalPhysicalStockQuantity(tenantId);
        long coverageDays = (dailySalesQty != null && dailySalesQty > 0 && physicalQty != null)
                ? Math.round(physicalQty.doubleValue() / dailySalesQty)
                : 0L;

        double inCashRevenue = purchaseRepository.sumInCashPaidRevenueBetween(tenantId, start, end);
        double installmentsRevenue = installmentRepository.sumPaidInstallmentsBetween(tenantId, start.toLocalDate(),
                end.toLocalDate());
        double revenue = inCashRevenue + installmentsRevenue;

        double grossMargin = revenue > 0 ? ((revenue - cmv) / revenue) * 100.0 : 0.0;
        double gmroi = costStockVal > 0 ? ((revenue - cmv) / costStockVal) : 0.0;

        BigDecimal totalStock = batchRepository.calculateTotalStockValue(tenantId);
        double totalStockVal = totalStock != null ? totalStock.doubleValue() : 0.0;

        BigDecimal totalLoss = BigDecimal.ZERO;
        List<InputBatch> expiredList = List.of();

        if (!start.toLocalDate().isAfter(cutoffDate)) {
            totalLoss = batchRepository.calculateTotalLossValue(tenantId, start.toLocalDate(), cutoffDate);
            expiredList = batchRepository.findExpiredBatches(tenantId, start.toLocalDate(), cutoffDate);
        }
        double totalLossVal = totalLoss != null ? totalLoss.doubleValue() : 0.0;

        double lossRate = (totalStockVal + totalLossVal) > 0
                ? (totalLossVal / (totalStockVal + totalLossVal)) * 100.0
                : 0.0;

        List<StockLossDetailDto> topLossBatches = expiredList.stream()
                .limit(100)
                .map(b -> {
                    BigDecimal unitCost = b.getCostPrice() != null && b.getCostPrice().getValue() != null
                            ? b.getCostPrice().getValue()
                            : (b.getInputProduct() != null && b.getInputProduct().getProductPrice() != null
                                    ? b.getInputProduct().getProductPrice().getValue()
                                    : BigDecimal.ZERO);
                    double qty = b.getCurrentQuantity() != null && b.getCurrentQuantity().getAmount() != null
                            ? b.getCurrentQuantity().getAmount().doubleValue()
                            : 0.0;
                    BigDecimal totalLost = unitCost.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
                    return new StockLossDetailDto(
                            b.getId(),
                            b.getBatchCode() != null ? b.getBatchCode() : ("LOTE-" + b.getId()),
                            resolveProductName(b),
                            qty,
                            unitCost,
                            totalLost,
                            "Perda por vencimento de validade",
                            b.getExpirationDate() != null ? b.getExpirationDate().getValue() : null);
                })
                .toList();

        return new StockBiDashboardDto(
                round(turnoverRate),
                coverageDays,
                round(lossRate),
                round(grossMargin),
                round(gmroi),
                round(totalStockVal),
                round(totalLossVal),
                topLossBatches);
    }

    private double round(double val) {
        return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private List<TopSellingProductDto> getAbcCurveProducts(LocalDateTime sinceDate, LocalDateTime untilDate) {
        Long tenantId = TenantContextHolder.getTenantId();
        List<TopSellingProductProjection> projections = purchaseRepository.findTopSellingProductsBetween(tenantId,
                sinceDate,
                untilDate, PageRequest.of(0, 10));

        if (projections == null || projections.isEmpty()) {
            return List.of();
        }

        double totalPeriodRevenue = projections.stream()
                .mapToDouble(p -> p.getTotalRevenue() != null ? p.getTotalRevenue() : 0.0)
                .sum();

        double cumulative = 0.0;
        List<TopSellingProductDto> list = new ArrayList<>();

        for (TopSellingProductProjection p : projections) {
            double rev = p.getTotalRevenue() != null ? p.getTotalRevenue() : 0.0;
            cumulative += rev;
            double share = totalPeriodRevenue > 0 ? (cumulative / totalPeriodRevenue) * 100.0 : 0.0;

            String abcClass = share <= 80.0 ? "A" : (share <= 95.0 ? "B" : "C");

            list.add(new TopSellingProductDto(
                    p.getProductId(),
                    p.getProductName(),
                    round(p.getTotalQuantitySold() != null ? p.getTotalQuantitySold() : 0.0),
                    round(rev),
                    p.getMeasureUnit(),
                    abcClass));
        }

        return list;
    }

    private List<TopClientDto> getAbcCurveClients(LocalDateTime sinceDate, LocalDateTime untilDate) {
        Long tenantId = TenantContextHolder.getTenantId();
        List<com.manager.coomanager.purchaseModule.repositories.projections.TopClientProjection> projections = purchaseRepository
                .findTopClientsBetween(tenantId, sinceDate, untilDate, PageRequest.of(0, 10));

        if (projections == null || projections.isEmpty()) {
            return List.of();
        }

        double totalPurchasedSum = projections.stream()
                .mapToDouble(p -> p.getTotalPurchased() != null ? p.getTotalPurchased() : 0.0)
                .sum();

        double cumulative = 0.0;
        List<TopClientDto> list = new ArrayList<>();

        for (var p : projections) {
            double val = p.getTotalPurchased() != null ? p.getTotalPurchased() : 0.0;
            cumulative += val;
            double share = totalPurchasedSum > 0 ? (cumulative / totalPurchasedSum) * 100.0 : 0.0;
            String abcClass = share <= 80.0 ? "A" : (share <= 95.0 ? "B" : "C");

            list.add(new TopClientDto(
                    p.getClientId(),
                    p.getClientName() != null ? p.getClientName() : "Cliente sem nome",
                    round(val),
                    p.getOrdersCount() != null ? p.getOrdersCount() : 0L,
                    abcClass));
        }

        return list;
    }

    private List<MonthlySalesDto> calculateMonthlySales(PeriodRange period) {
        Long tenantId = TenantContextHolder.getTenantId();
        YearMonth startMonth;
        YearMonth endMonth;

        if (period.isFullYear()) {
            startMonth = YearMonth.of(period.resolvedYear(), 1);
            endMonth = YearMonth.of(period.resolvedYear(), 12);
        } else {
            endMonth = YearMonth.of(period.resolvedYear(), period.resolvedMonth());
            startMonth = endMonth.minusMonths(5);
        }

        LocalDateTime sinceDate = startMonth.atDay(1).atStartOfDay();
        LocalDateTime untilDate = endMonth.atEndOfMonth().atTime(23, 59, 59);

        List<InputPurchase> purchases = purchaseRepository.findPaidPurchasesBetween(tenantId, sinceDate, untilDate);

        Map<YearMonth, List<InputPurchase>> purchasesByMonth = purchases.stream()
                .filter(p -> p.getEmissionDate() != null)
                .collect(Collectors.groupingBy(p -> YearMonth.from(p.getEmissionDate())));

        List<MonthlySalesDto> result = new ArrayList<>();
        YearMonth cursor = startMonth;
        Locale ptBr = Locale.of("pt", "BR");

        while (!cursor.isAfter(endMonth)) {
            List<InputPurchase> monthPurchases = purchasesByMonth.getOrDefault(cursor, List.of());

            double totalMonthValue = monthPurchases.stream()
                    .filter(p -> p.getTotalValue() != null && p.getTotalValue().getValue() != null)
                    .mapToDouble(p -> p.getTotalValue().getValue().doubleValue())
                    .sum();

            BigDecimal roundedTotal = BigDecimal.valueOf(totalMonthValue).setScale(2, RoundingMode.HALF_UP);
            String rawMonth = cursor.getMonth().getDisplayName(TextStyle.SHORT, ptBr).replace(".", "");
            String formattedMonth = rawMonth.substring(0, 1).toUpperCase(ptBr) + rawMonth.substring(1);
            String label = formattedMonth + "/" + cursor.getYear();

            result.add(new MonthlySalesDto(
                    cursor.getYear(),
                    cursor.getMonthValue(),
                    label,
                    roundedTotal.doubleValue(),
                    (long) monthPurchases.size()));

            cursor = cursor.plusMonths(1);
        }

        return result;
    }
}
