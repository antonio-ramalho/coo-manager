package com.manager.coomanager.purchaseModule.services;

import com.manager.coomanager.shared.domain.valueobjects.ExpirationDate;
import com.manager.coomanager.shared.domain.valueobjects.Ncm;
import com.manager.coomanager.shared.domain.valueobjects.Price;
import com.manager.coomanager.shared.domain.valueobjects.Quantity;
import com.manager.coomanager.purchaseModule.entities.InputProduct;
import com.manager.coomanager.productModule.enums.MeasureUnit;
import com.manager.coomanager.purchaseModule.dto.dashboard.ExpiredBatchDto;
import com.manager.coomanager.purchaseModule.dto.dashboard.ExpiringBatchDto;
import com.manager.coomanager.purchaseModule.dto.dashboard.InventoryDashboardDto;
import com.manager.coomanager.purchaseModule.dto.dashboard.SalesDashboardDto;
import com.manager.coomanager.purchaseModule.entities.InputBatch;
import com.manager.coomanager.purchaseModule.entities.InputPurchase;
import com.manager.coomanager.shared.domain.person.Person;
import com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus;
import com.manager.coomanager.purchaseModule.repositories.InputBatchRepository;
import com.manager.coomanager.purchaseModule.repositories.InputPurchaseRepository;
import com.manager.coomanager.purchaseModule.services.impl.InventoryDashboardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryDashboardServiceTest {

    @Mock
    private InputBatchRepository batchRepository;

    @Mock
    private InputPurchaseRepository purchaseRepository;

    @Mock
    private com.manager.coomanager.purchaseModule.repositories.PurchaseInstallmentRepository installmentRepository;

    @InjectMocks
    private InventoryDashboardServiceImpl dashboardService;

    private InputProduct testProduct;
    private InputBatch expiringBatch;

    @BeforeEach
    void setUp() {
        testProduct = new InputProduct(
                MeasureUnit.KILOGRAM,
                new Ncm("31010000"),
                "Adubo Fosfatado",
                new Price(new BigDecimal("500.00")),
                "ADUBO-01");
        ReflectionTestUtils.setField(testProduct, "id", 1L);

        Quantity qty = new Quantity(new BigDecimal("20.00"));
        expiringBatch = new InputBatch(qty, testProduct, qty, new ExpirationDate(LocalDate.now().plusDays(2)));
        ReflectionTestUtils.setField(expiringBatch, "id", 100L);
    }

    @Test
    @DisplayName("Deve consolidar métricas de BI e status de ocupação no getDashboardSummary")
    void shouldConsolidateDashboardSummaryCorrectly() {
        when(batchRepository.calculateTotalStockValue(any())).thenReturn(new BigDecimal("10000.00"));
        when(batchRepository.countByProductStatus(any(), any())).thenReturn(10L, 6L, 4L);
        when(batchRepository.findExpiringBatches(any(), any(), any())).thenReturn(List.of(expiringBatch));

        InventoryDashboardDto summary = dashboardService.getDashboardSummary();

        assertThat(summary).isNotNull();
        assertThat(summary.totalStockValue()).isEqualByComparingTo(new BigDecimal("10000.00"));

        assertThat(summary.occupancy().totalProducts()).isEqualTo(20L);
        assertThat(summary.occupancy().inStockCount()).isEqualTo(10L);
        assertThat(summary.occupancy().lowStockCount()).isEqualTo(6L);
        assertThat(summary.occupancy().outOfStockCount()).isEqualTo(4L);

        assertThat(summary.expiringBatches()).hasSize(1);
    }

    @Test
    @DisplayName("Deve retornar lotes próximos do vencimento com dias restantes calculados")
    void shouldReturnExpiringBatchesWithCalculatedRemainingDays() {
        when(batchRepository.findExpiringBatches(any(), any(), any())).thenReturn(List.of(expiringBatch));

        List<ExpiringBatchDto> result = dashboardService.getExpiringBatches(3);

        assertThat(result).hasSize(1);
        ExpiringBatchDto dto = result.getFirst();
        assertThat(dto.productName()).isEqualTo("Adubo Fosfatado");
        assertThat(dto.batchId()).isEqualTo(100L);
        assertThat(dto.daysRemaining()).isLessThanOrEqualTo(2L);
        assertThat(dto.currentQuantity()).isEqualTo(20.0);
    }

    @Test
    @DisplayName("Deve retornar lotes vencidos dentro da janela informada com dias expirados calculados")
    void shouldReturnExpiredBatchesWithCalculatedExpiredDays() {
        Quantity qty = new Quantity(new BigDecimal("10.00"));
        InputBatch expiredBatch = new InputBatch(qty, testProduct, qty,
                new ExpirationDate(LocalDate.now().plusDays(1)));
        ReflectionTestUtils.setField(expiredBatch, "id", 200L);
        ReflectionTestUtils.setField(expiredBatch.getExpirationDate(), "value", LocalDate.now().minusDays(4));

        when(batchRepository.findExpiredBatches(any(), any(), any())).thenReturn(List.of(expiredBatch));

        List<ExpiredBatchDto> result = dashboardService.getExpiredBatches(7);

        assertThat(result).hasSize(1);
        ExpiredBatchDto dto = result.getFirst();
        assertThat(dto.batchId()).isEqualTo(200L);
        assertThat(dto.productName()).isEqualTo("Adubo Fosfatado");
        assertThat(dto.daysExpired()).isEqualTo(4L);
        assertThat(dto.currentQuantity()).isEqualTo(10.0);
    }

    @Test

    @DisplayName("Deve retornar lista vazia quando não houver lotes vencidos no período")
    void shouldReturnEmptyListWhenNoExpiredBatches() {
        when(batchRepository.findExpiredBatches(any(), any(), any())).thenReturn(Collections.emptyList());

        List<ExpiredBatchDto> result = dashboardService.getExpiredBatches(30);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Deve calcular métricas gerenciais do painel de vendas corretamente")
    void shouldCalculateSalesDashboardMetricsCorrectly() {
        when(purchaseRepository.sumInCashPaidRevenueBetween(any(), any(), any())).thenReturn(1000.0);
        when(installmentRepository.sumPaidInstallmentsBetween(any(), any(), any())).thenReturn(500.0);
        when(purchaseRepository.countOrdersBetween(any(), any(), any())).thenReturn(5L);
        when(purchaseRepository.sumItemsQuantityBetween(any(), any(), any())).thenReturn(20.0);
        when(purchaseRepository.findTopSellingProductsBetween(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(purchaseRepository.findTopClientsBetween(any(), any(), any(), any())).thenReturn(Collections.emptyList());

        Person client = mock(Person.class);
        InputPurchase purchase = new InputPurchase(client);
        ReflectionTestUtils.setField(purchase, "totalValue", new Price(new BigDecimal("200.00")));
        ReflectionTestUtils.setField(purchase, "emissionDate", LocalDateTime.now());

        when(purchaseRepository.findPaidPurchasesBetween(any(), any(), any())).thenReturn(List.of(purchase));

        when(installmentRepository.sumOverdueInstallments(any(), any())).thenReturn(50.0);
        when(installmentRepository.sumTotalInstallmentsReceivable(any())).thenReturn(1000.0);

        SalesDashboardDto salesDashboard = dashboardService.getSalesDashboard(null, null);

        assertThat(salesDashboard).isNotNull();
        assertThat(salesDashboard.totalRevenue()).isEqualTo(1500.0);
        assertThat(salesDashboard.averageTicket()).isEqualTo(300.0);
        assertThat(salesDashboard.itemsPerOrder()).isEqualTo(4.0);
        assertThat(salesDashboard.defaultRate()).isEqualTo(5.0);
        assertThat(salesDashboard.monthlySales()).hasSize(12);
        assertThat(salesDashboard.topSellingProducts()).isEmpty();
        assertThat(salesDashboard.topClients()).isEmpty();

        SalesDashboardDto monthlyDashboard = dashboardService.getSalesDashboard(11, 2026);
        assertThat(monthlyDashboard.monthlySales()).hasSize(6);
    }

    @Test
    @DisplayName("Deve calcular métricas de BI de estoque (Giro, Cobertura, Margem, GMROI)")
    void shouldCalculateStockBiDashboardCorrectly() {
        when(batchRepository.calculateCostOfGoodsSoldBetween(any(), any(), any())).thenReturn(800.0);
        when(batchRepository.calculateTotalCostStockValue(any())).thenReturn(new BigDecimal("2000.00"));
        when(batchRepository.calculateAverageDailySalesQuantity(any(), any(), any())).thenReturn(10.0);
        when(batchRepository.calculateTotalPhysicalStockQuantity(any())).thenReturn(new BigDecimal("300.00"));
        when(purchaseRepository.sumInCashPaidRevenueBetween(any(), any(), any())).thenReturn(1000.0);
        when(installmentRepository.sumPaidInstallmentsBetween(any(), any(), any())).thenReturn(200.0);
        when(batchRepository.calculateTotalStockValue(any())).thenReturn(new BigDecimal("3000.00"));
        when(batchRepository.calculateTotalLossValue(any(), any(), any())).thenReturn(new BigDecimal("150.00"));
        when(batchRepository.findExpiredBatches(any(), any(), any())).thenReturn(Collections.emptyList());

        var bi = dashboardService.getStockBiDashboard(null, null);

        assertThat(bi).isNotNull();
        assertThat(bi.turnoverRate()).isEqualTo(0.4);
        assertThat(bi.coverageDays()).isEqualTo(30L);
        assertThat(bi.grossMargin()).isGreaterThan(0.0);
        assertThat(bi.totalStockValue()).isEqualTo(3000.0);
    }
}
