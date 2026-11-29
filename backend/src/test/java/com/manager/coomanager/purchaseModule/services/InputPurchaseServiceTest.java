package com.manager.coomanager.purchaseModule.services;

import com.manager.coomanager.cooperativeModule.repositories.CooperativeRepository;
import com.manager.coomanager.purchaseModule.repositories.PurchaseInstallmentRepository;
import com.manager.coomanager.shared.domain.exceptions.DomainException;
import com.manager.coomanager.shared.domain.exceptions.ResourceNotFoundException;
import com.manager.coomanager.shared.domain.valueobjects.ExpirationDate;
import com.manager.coomanager.shared.domain.valueobjects.Ncm;
import com.manager.coomanager.shared.domain.valueobjects.Price;
import com.manager.coomanager.shared.domain.valueobjects.Quantity;
import com.manager.coomanager.shared.domain.person.Person;
import com.manager.coomanager.customerModule.repositories.PersonRepository;
import com.manager.coomanager.purchaseModule.entities.InputProduct;
import com.manager.coomanager.productModule.enums.MeasureUnit;
import com.manager.coomanager.purchaseModule.dto.inputPurchase.InputPurchaseDto;
import com.manager.coomanager.purchaseModule.dto.inputPurchase.InputPurchaseInsertDto;
import com.manager.coomanager.purchaseModule.dto.inputPurchase.InputPurchaseTableDto;
import com.manager.coomanager.purchaseModule.dto.inputPurchase.InstallmentAlertDto;
import com.manager.coomanager.purchaseModule.dto.inputPurchase.RefundPurchaseDto;
import com.manager.coomanager.purchaseModule.dto.inputPurchaseItem.InputPurchaseItemInsertDto;
import com.manager.coomanager.purchaseModule.entities.InputBatch;
import com.manager.coomanager.purchaseModule.entities.InputPurchase;
import com.manager.coomanager.purchaseModule.entities.PurchaseInstallment;
import com.manager.coomanager.purchaseModule.enums.InstallmentStatus;
import com.manager.coomanager.purchaseModule.enums.PaymentCondition;
import com.manager.coomanager.purchaseModule.enums.PaymentMethod;
import com.manager.coomanager.purchaseModule.enums.PaymentStatus;
import com.manager.coomanager.purchaseModule.repositories.InputBatchRepository;
import com.manager.coomanager.purchaseModule.repositories.InputPurchaseRepository;
import com.manager.coomanager.purchaseModule.services.impl.BatchStockAvailabilityValidator;
import com.manager.coomanager.purchaseModule.services.impl.InputPurchaseServiceImpl;
import com.manager.coomanager.purchaseModule.services.validator.NonExpiredBatchValidator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InputPurchaseServiceTest {

    @Mock
    private InputPurchaseRepository purchaseRepository;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private InputBatchRepository batchRepository;

    @Mock
    private PurchaseInstallmentRepository installmentRepository;

    @Mock
    private CooperativeRepository cooperativeRepository;

    private InputPurchaseServiceImpl purchaseService;

    private Person mockPerson;
    private InputProduct testProduct;
    private InputBatch testBatch;

    @BeforeEach
    void setUp() {
        purchaseService = new InputPurchaseServiceImpl(
                purchaseRepository,
                personRepository,
                batchRepository,
                installmentRepository,
                cooperativeRepository,
                List.of(new BatchStockAvailabilityValidator(), new NonExpiredBatchValidator()));
        mockPerson = mock(Person.class);
        ReflectionTestUtils.setField(mockPerson, "id", 1L);
        lenient().when(mockPerson.getLegalName()).thenReturn("Carlos Ferreira");

        testProduct = new InputProduct(
                MeasureUnit.KILOGRAM,
                new Ncm("31010000"),
                "Adubo Bio",
                new Price(new BigDecimal("20.00")),
                "PROD-10");
        ReflectionTestUtils.setField(testProduct, "id", 100L);

        Quantity initialQty = new Quantity(new BigDecimal("50.00"));
        testBatch = new InputBatch(initialQty, testProduct, initialQty,
                new ExpirationDate(LocalDate.now().plusMonths(4)));
        ReflectionTestUtils.setField(testBatch, "id", 200L);
    }

    @Test
    @DisplayName("Deve processar compra com sucesso, deduzindo do estoque do lote e calculando valor total")
    void shouldProcessPurchaseSuccessfully() {
        InputPurchaseItemInsertDto itemDto = new InputPurchaseItemInsertDto(200L, 5.0);
        InputPurchaseInsertDto insertDto = new InputPurchaseInsertDto(1L, List.of(itemDto));

        when(personRepository.findById(1L)).thenReturn(Optional.of(mockPerson));
        when(batchRepository.findById(200L)).thenReturn(Optional.of(testBatch));
        when(purchaseRepository.save(any(InputPurchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InputPurchaseDto result = purchaseService.processPurchase(insertDto);

        assertThat(result).isNotNull();
        assertThat(testBatch.getCurrentQuantity().getAmount()).isEqualByComparingTo(new BigDecimal("45.00"));
        assertThat(result.totalValue()).isEqualTo(100.0);
        verify(purchaseRepository, times(1)).save(any(InputPurchase.class));
    }

    @Test
    @DisplayName("Deve processar compra à vista com liquidação imediata com sucesso")
    void shouldProcessPurchaseWithImmediatePaymentSuccessfully() {
        InputPurchaseItemInsertDto itemDto = new InputPurchaseItemInsertDto(200L, 5.0);
        InputPurchaseInsertDto insertDto = new InputPurchaseInsertDto(
                1L,
                List.of(itemDto),
                PaymentMethod.PIX,
                PaymentCondition.IN_CASH,
                1,
                null,
                30,
                true
        );

        when(personRepository.findById(1L)).thenReturn(Optional.of(mockPerson));
        when(batchRepository.findById(200L)).thenReturn(Optional.of(testBatch));
        when(purchaseRepository.save(any(InputPurchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InputPurchaseDto result = purchaseService.processPurchase(insertDto);

        assertThat(result).isNotNull();
        assertThat(result.paymentStatus()).isEqualTo("PAID");
        assertThat(result.installments()).hasSize(1);
        assertThat(result.installments().get(0).status()).isEqualTo("PAID");
        verify(purchaseRepository, times(1)).save(any(InputPurchase.class));
    }

    @Test
    @DisplayName("Deve lançar DomainException ao tentar processar compra sem nenhum item")
    void shouldThrowExceptionWhenItemsListIsEmpty() {
        InputPurchaseInsertDto emptyDto = new InputPurchaseInsertDto(1L, List.of());

        assertThatThrownBy(() -> purchaseService.processPurchase(emptyDto))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("É necessário que exista pelo menos um item");

        verify(purchaseRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve cancelar compra pendente e estornar o estoque para o lote")
    void shouldCancelPendingPurchaseAndRestoreStock() {
        InputPurchase purchase = new InputPurchase(mockPerson);
        ReflectionTestUtils.setField(purchase, "id", 10L);

        Quantity qty = new Quantity(new BigDecimal("10.00"));
        com.manager.coomanager.purchaseModule.entities.InputPurchaseItem item = new com.manager.coomanager.purchaseModule.entities.InputPurchaseItem(
                qty, testProduct.getProductPrice(), testBatch);
        purchase.addItem(item);

        assertThat(testBatch.getCurrentQuantity().getAmount()).isEqualByComparingTo(new BigDecimal("40.00"));

        when(purchaseRepository.findById(10L)).thenReturn(Optional.of(purchase));

        purchaseService.cancelPurchase(10L);

        assertThat(purchase.getStatus()).isEqualTo(PaymentStatus.CANCELED);
        assertThat(testBatch.getCurrentQuantity().getAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
        verify(purchaseRepository).save(purchase);
    }

    @Test
    @DisplayName("Deve lançar DomainException ao tentar cancelar uma compra que já foi paga")
    void shouldThrowExceptionWhenCancellingPaidPurchase() {
        InputPurchase purchase = new InputPurchase(mockPerson);
        purchase.markAsPaid();
        ReflectionTestUtils.setField(purchase, "id", 15L);

        when(purchaseRepository.findById(15L)).thenReturn(Optional.of(purchase));

        assertThatThrownBy(() -> purchaseService.cancelPurchase(15L))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Transição de status inválida de Pago para Cancelado.");

        verify(purchaseRepository, never()).save(purchase);
    }

    @Test
    @DisplayName("Deve registrar pagamento com sucesso alterando status para PAID")
    void shouldRegisterPaymentSuccessfully() {
        InputPurchase purchase = new InputPurchase(mockPerson);
        ReflectionTestUtils.setField(purchase, "id", 20L);

        when(purchaseRepository.findById(20L)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(any(InputPurchase.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InputPurchaseDto result = purchaseService.registerPayment(20L);

        assertThat(result.paymentStatus()).isEqualTo(PaymentStatus.PAID.name());
        assertThat(result.paymentStatusDescription()).isEqualTo(PaymentStatus.PAID.getDescription());
        verify(purchaseRepository).save(purchase);
    }

    @Test
    @DisplayName("Deve buscar vendas paginadas com mapeamento de UUID e normalização de prefixo VND- na pesquisa")
    void shouldSearchPurchasesPagedSuccessfully() {
        InputPurchase purchase = new InputPurchase(mockPerson);
        ReflectionTestUtils.setField(purchase, "id", 50L);
        ReflectionTestUtils.setField(purchase, "emissionDate", LocalDateTime.now());

        Page<InputPurchase> purchasePage = new PageImpl<>(List.of(purchase), PageRequest.of(0, 10), 1);
        when(purchaseRepository.searchPurchases(eq("VND-550E"), eq("550E"), any(PageRequest.class)))
                .thenReturn(purchasePage);

        Page<InputPurchaseTableDto> result = purchaseService.searchPurchases(0, 10, "VND-550E");

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().getFirst().clientName()).isEqualTo("Carlos Ferreira");
        assertThat(result.getContent().getFirst().uuid()).isEqualTo(purchase.getUuid().toString());
    }

    @Test
    @DisplayName("Deve buscar alertas de parcelas a vencer e vencidas com sucesso")
    void shouldFindInstallmentAlertsSuccessfully() {
        InputPurchase purchase = new InputPurchase(mockPerson);
        ReflectionTestUtils.setField(purchase, "id", 60L);
        ReflectionTestUtils.setField(purchase, "emissionDate", LocalDateTime.now());

        PurchaseInstallment instUpcoming = new PurchaseInstallment(
                purchase, 1, LocalDate.now().plusDays(2), new Price(new BigDecimal("100.00")), InstallmentStatus.PENDING);
        ReflectionTestUtils.setField(instUpcoming, "id", 101L);

        PurchaseInstallment instOverdue = new PurchaseInstallment(
                purchase, 2, LocalDate.now().minusDays(3), new Price(new BigDecimal("150.00")), InstallmentStatus.OVERDUE);
        ReflectionTestUtils.setField(instOverdue, "id", 102L);

        when(installmentRepository.findUpcomingInstallments(any(), any(), any()))
                .thenReturn(List.of(instUpcoming));
        when(installmentRepository.findOverdueInstallments(any(), any()))
                .thenReturn(List.of(instOverdue));

        InstallmentAlertDto alerts = purchaseService.getInstallmentAlerts(5);

        assertThat(alerts).isNotNull();
        assertThat(alerts.upcomingCount()).isEqualTo(1);
        assertThat(alerts.upcomingTotalValue()).isEqualTo(100.0);
        assertThat(alerts.overdueCount()).isEqualTo(1);
        assertThat(alerts.overdueTotalValue()).isEqualTo(150.0);
    }

    @Test
    @DisplayName("Deve quitar parcela individual e atualizar status da venda para PARTIALLY_PAID")
    void shouldPayInstallmentSuccessfully() {
        InputPurchase purchase = new InputPurchase(mockPerson);
        ReflectionTestUtils.setField(purchase, "id", 70L);
        ReflectionTestUtils.setField(purchase, "emissionDate", LocalDateTime.now());
        ReflectionTestUtils.setField(purchase, "totalValue", new Price(new BigDecimal("200.00")));
        ReflectionTestUtils.setField(purchase, "paymentCondition", PaymentCondition.INSTALLMENT);
        purchase.generateInstallments(2, LocalDate.now().plusDays(10), 30, false);

        PurchaseInstallment firstInst = purchase.getInstallments().getFirst();
        ReflectionTestUtils.setField(firstInst, "id", 201L);
        PurchaseInstallment secondInst = purchase.getInstallments().getLast();
        ReflectionTestUtils.setField(secondInst, "id", 202L);

        when(purchaseRepository.findById(70L)).thenReturn(Optional.of(purchase));
        when(purchaseRepository.save(any(InputPurchase.class))).thenAnswer(i -> i.getArgument(0));

        InputPurchaseDto result = purchaseService.payInstallment(70L, 201L, LocalDate.now());

        assertThat(result).isNotNull();
        assertThat(firstInst.getStatus()).isEqualTo(InstallmentStatus.PAID);
        assertThat(purchase.getStatus()).isEqualTo(PaymentStatus.PARTIALLY_PAID);
        verify(purchaseRepository).save(purchase);
    }

    @Test
    @DisplayName("Deve comparar igualdade entre vendas utilizando o UUID de BaseReceipt")
    void shouldComparePurchasesByUuid() {
        InputPurchase first = new InputPurchase(mockPerson);
        InputPurchase second = new InputPurchase(mockPerson);
        ReflectionTestUtils.setField(first, "id", 1L);
        ReflectionTestUtils.setField(second, "id", 1L);

        assertThat(first).isNotEqualTo(second);

        ReflectionTestUtils.setField(second, "uuid", first.getUuid());
        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao tentar processar compra para cliente inexistente")
    void shouldThrowResourceNotFoundExceptionWhenFarmerNotFound() {
        InputPurchaseItemInsertDto itemDto = new InputPurchaseItemInsertDto(200L, 2.0);
        InputPurchaseInsertDto dto = new InputPurchaseInsertDto(999L, List.of(itemDto));

        when(personRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.processPurchase(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("não foi encontrado");
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao tentar processar compra com lote inexistente")
    void shouldThrowResourceNotFoundExceptionWhenBatchNotFound() {
        InputPurchaseItemInsertDto itemDto = new InputPurchaseItemInsertDto(999L, 2.0);
        InputPurchaseInsertDto dto = new InputPurchaseInsertDto(1L, List.of(itemDto));

        when(personRepository.findById(1L)).thenReturn(Optional.of(mockPerson));
        when(batchRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.processPurchase(dto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Lote de insumo não encontrado");
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao registrar pagamento para venda inexistente")
    void shouldThrowResourceNotFoundExceptionWhenPurchaseNotFoundOnPayment() {
        when(purchaseRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purchaseService.registerPayment(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Venda não encontrada");
    }

    @Test
    @DisplayName("Deve lançar DomainException via BatchStockAvailabilityValidator quando quantidade solicitada exceder estoque")
    void shouldThrowDomainExceptionWhenQuantityExceedsAvailableStock() {
        InputPurchaseItemInsertDto itemDto = new InputPurchaseItemInsertDto(200L, 100.0);
        InputPurchaseInsertDto dto = new InputPurchaseInsertDto(1L, List.of(itemDto));

        when(personRepository.findById(1L)).thenReturn(Optional.of(mockPerson));
        when(batchRepository.findById(200L)).thenReturn(Optional.of(testBatch));

        assertThatThrownBy(() -> purchaseService.processPurchase(dto))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Saldo insuficiente no lote");

        verify(purchaseRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve lançar DomainException via NonExpiredBatchValidator quando lote estiver vencido")
    void shouldThrowDomainExceptionWhenBatchIsExpired() {
        ExpirationDate expDate = new ExpirationDate(LocalDate.now().plusDays(10));
        ReflectionTestUtils.setField(expDate, "value", LocalDate.now().minusDays(1));

        InputBatch expiredBatch = new InputBatch(
                new Quantity(new BigDecimal("50.00")),
                testProduct,
                new Quantity(new BigDecimal("50.00")),
                expDate);
        ReflectionTestUtils.setField(expiredBatch, "id", 201L);

        InputPurchaseItemInsertDto itemDto = new InputPurchaseItemInsertDto(201L, 5.0);
        InputPurchaseInsertDto dto = new InputPurchaseInsertDto(1L, List.of(itemDto));

        when(personRepository.findById(1L)).thenReturn(Optional.of(mockPerson));
        when(batchRepository.findById(201L)).thenReturn(Optional.of(expiredBatch));

        assertThatThrownBy(() -> purchaseService.processPurchase(dto))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("está vencido desde");

        verify(purchaseRepository, never()).save(any());
    }
}
