package com.manager.coomanager.purchaseModule.services.impl;

import com.manager.coomanager.cooperativeModule.entities.Cooperative;
import com.manager.coomanager.cooperativeModule.repositories.CooperativeRepository;
import com.manager.coomanager.customerModule.repositories.PersonRepository;
import com.manager.coomanager.infrastructure.multitenancy.TenantContextHolder;
import com.manager.coomanager.purchaseModule.dto.inputPurchase.*;
import com.manager.coomanager.purchaseModule.dto.inputPurchaseItem.InputPurchaseItemInsertDto;
import com.manager.coomanager.purchaseModule.entities.InputBatch;
import com.manager.coomanager.purchaseModule.entities.InputPurchase;
import com.manager.coomanager.purchaseModule.entities.InputPurchaseItem;
import com.manager.coomanager.purchaseModule.entities.PurchaseInstallment;
import com.manager.coomanager.purchaseModule.enums.InstallmentStatus;
import com.manager.coomanager.purchaseModule.enums.PaymentCondition;
import com.manager.coomanager.purchaseModule.enums.PaymentMethod;
import com.manager.coomanager.purchaseModule.enums.PaymentStatus;
import com.manager.coomanager.purchaseModule.repositories.InputBatchRepository;
import com.manager.coomanager.purchaseModule.repositories.InputPurchaseRepository;
import com.manager.coomanager.purchaseModule.repositories.PurchaseInstallmentRepository;
import com.manager.coomanager.purchaseModule.services.interfaces.InputPurchaseService;
import com.manager.coomanager.purchaseModule.services.util.SaleReceiptPdfGenerator;
import com.manager.coomanager.purchaseModule.services.validator.PurchaseItemValidationStrategy;
import com.manager.coomanager.shared.domain.exceptions.DomainException;
import com.manager.coomanager.shared.domain.exceptions.ResourceNotFoundException;
import com.manager.coomanager.shared.domain.person.Person;
import com.manager.coomanager.shared.domain.valueobjects.Quantity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class InputPurchaseServiceImpl implements InputPurchaseService {

    private final InputPurchaseRepository purchaseRepository;
    private final PersonRepository personRepository;
    private final InputBatchRepository batchRepository;
    private final PurchaseInstallmentRepository installmentRepository;
    private final CooperativeRepository cooperativeRepository;
    private final List<PurchaseItemValidationStrategy> itemValidators;

    public InputPurchaseServiceImpl(
            InputPurchaseRepository purchaseRepository,
            PersonRepository personRepository,
            InputBatchRepository batchRepository,
            PurchaseInstallmentRepository installmentRepository,
            CooperativeRepository cooperativeRepository,
            List<PurchaseItemValidationStrategy> itemValidators) {
        this.purchaseRepository = purchaseRepository;
        this.personRepository = personRepository;
        this.batchRepository = batchRepository;
        this.installmentRepository = installmentRepository;
        this.cooperativeRepository = cooperativeRepository;
        this.itemValidators = itemValidators;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InputPurchaseMinDto> findAllByStatus() {
        List<InputPurchase> list = purchaseRepository.findAllByStatus(PaymentStatus.PAID);
        return list.stream().map(InputPurchaseMinDto::new).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InputPurchaseTableDto> searchPurchases(int page, int size, String searchTerm) {
        PageRequest pageRequest = PageRequest.of(page, size);
        String codeTerm = normalizeSaleCodeSearchTerm(searchTerm);
        Page<InputPurchase> purchasePage = purchaseRepository.searchPurchases(searchTerm, codeTerm, pageRequest);
        return purchasePage.map(InputPurchaseTableDto::new);
    }

    private String normalizeSaleCodeSearchTerm(String searchTerm) {
        if (searchTerm == null) {
            return "";
        }
        String clean = searchTerm.trim().toUpperCase();
        if (clean.startsWith("VND-")) {
            clean = clean.substring(4);
        }
        return clean;
    }

    @Override
    @Transactional(readOnly = true)
    public InputPurchaseDto findById(Long id) {
        InputPurchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada com o código informado."));
        return new InputPurchaseDto(purchase);
    }

    @Override
    @Transactional
    public InputPurchaseDto processPurchase(InputPurchaseInsertDto dto) {
        if (dto.items() == null || dto.items().isEmpty()) {
            throw new DomainException("É necessário que exista pelo menos um item na venda.");
        }

        Person person = personRepository.findById(dto.farmerId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente ou cooperado não foi encontrado. Por favor, verifique o cadastro."));

        PaymentMethod method = dto.paymentMethod() != null ? dto.paymentMethod() : PaymentMethod.CASH;
        PaymentCondition condition = dto.paymentCondition() != null ? dto.paymentCondition() : PaymentCondition.IN_CASH;

        InputPurchase purchase = new InputPurchase(person, method, condition);

        for (InputPurchaseItemInsertDto itemDto : dto.items()) {
            InputBatch batch = batchRepository.findById(itemDto.batchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Lote de insumo não encontrado. Verifique o estoque."));

            if (itemValidators != null) {
                for (PurchaseItemValidationStrategy validator : itemValidators) {
                    validator.validate(batch, itemDto.quantity());
                }
            }

            Quantity quantity = new Quantity(new BigDecimal(itemDto.quantity()));
            InputPurchaseItem item = new InputPurchaseItem(quantity, batch.getInputProduct().getProductPrice(), batch);
            purchase.addItem(item);
        }

        int count = dto.installmentCount() != null ? dto.installmentCount() : 1;
        int interval = dto.intervalDays() != null ? dto.intervalDays() : 30;
        boolean immediate = Boolean.TRUE.equals(dto.immediatePayment());
        purchase.generateInstallments(count, dto.firstDueDate(), interval, immediate);

        purchase = purchaseRepository.save(purchase);
        return new InputPurchaseDto(purchase);
    }

    @Override
    @Transactional
    public InputPurchaseDto registerPayment(Long id) {
        InputPurchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada para registro de liquidação."));

        purchase.markAsPaid();
        for (PurchaseInstallment inst : purchase.getInstallments()) {
            if (inst.getStatus() != InstallmentStatus.PAID) {
                inst.markAsPaid(LocalDate.now());
            }
        }
        purchase = purchaseRepository.save(purchase);
        return new InputPurchaseDto(purchase);
    }

    @Override
    @Transactional
    public void cancelPurchase(Long id) {
        InputPurchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada para cancelamento."));

        purchase.cancelPurchase();
        purchaseRepository.save(purchase);
    }

    @Override
    @Transactional
    public InputPurchaseDto payInstallment(Long purchaseId, Long installmentId, LocalDate paymentDate) {
        InputPurchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada para quitação da parcela."));

        purchase.payInstallment(installmentId, paymentDate);
        purchase = purchaseRepository.save(purchase);
        return new InputPurchaseDto(purchase);
    }

    @Override
    @Transactional
    public InputPurchaseDto refundPurchase(Long purchaseId, String reason) {
        InputPurchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada para realização do estorno."));

        purchase.refundPurchase(reason);
        purchase = purchaseRepository.save(purchase);
        return new InputPurchaseDto(purchase);
    }

    @Override
    @Transactional(readOnly = true)
    public InstallmentAlertDto getInstallmentAlerts(int days) {
        Long tenantId = TenantContextHolder.getTenantId();
        LocalDate today = LocalDate.now();
        LocalDate targetDate = today.plusDays(days > 0 ? days : 5);

        List<PurchaseInstallment> upcoming = installmentRepository.findUpcomingInstallments(tenantId, today, targetDate);
        List<PurchaseInstallment> overdue = installmentRepository.findOverdueInstallments(tenantId, today);

        List<PurchaseInstallmentAlertItemDto> upcomingItems = upcoming.stream().map(inst -> {
            long daysRemaining = Math.max(0, ChronoUnit.DAYS.between(today, inst.getDueDate()));
            String receiptCode = inst.getInputPurchase().getUuid() != null
                    ? inst.getInputPurchase().getUuid().toString().substring(0, 8).toUpperCase()
                    : "S/N";
            String clientName = inst.getInputPurchase().getPerson() != null
                    ? inst.getInputPurchase().getPerson().getLegalName()
                    : "Cliente não informado";

            return new PurchaseInstallmentAlertItemDto(
                    inst.getId(),
                    inst.getInputPurchase().getId(),
                    receiptCode,
                    clientName,
                    inst.getInstallmentNumber(),
                    inst.getDueDate(),
                    inst.getValue() != null && inst.getValue().getValue() != null ? inst.getValue().getValue().doubleValue() : 0.0,
                    inst.getStatus().name(),
                    inst.getStatus().getDescription(),
                    daysRemaining
            );
        }).toList();

        List<PurchaseInstallmentAlertItemDto> overdueItems = overdue.stream().map(inst -> {
            long daysOverdue = Math.max(1, ChronoUnit.DAYS.between(inst.getDueDate(), today));
            String receiptCode = inst.getInputPurchase().getUuid() != null
                    ? inst.getInputPurchase().getUuid().toString().substring(0, 8).toUpperCase()
                    : "S/N";
            String clientName = inst.getInputPurchase().getPerson() != null
                    ? inst.getInputPurchase().getPerson().getLegalName()
                    : "Cliente não informado";

            return new PurchaseInstallmentAlertItemDto(
                    inst.getId(),
                    inst.getInputPurchase().getId(),
                    receiptCode,
                    clientName,
                    inst.getInstallmentNumber(),
                    inst.getDueDate(),
                    inst.getValue() != null && inst.getValue().getValue() != null ? inst.getValue().getValue().doubleValue() : 0.0,
                    inst.getStatus().name(),
                    inst.getStatus().getDescription(),
                    daysOverdue
            );
        }).toList();

        double upcomingTotal = upcomingItems.stream().mapToDouble(PurchaseInstallmentAlertItemDto::value).sum();
        double overdueTotal = overdueItems.stream().mapToDouble(PurchaseInstallmentAlertItemDto::value).sum();

        return new InstallmentAlertDto(
                upcomingItems,
                overdueItems,
                upcomingTotal,
                overdueTotal,
                upcomingItems.size(),
                overdueItems.size()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateReceiptPdf(Long purchaseId) {
        InputPurchase purchase = purchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Venda não encontrada para emissão de comprovante."));

        Long tenantId = TenantContextHolder.getTenantId();
        Cooperative coop = null;
        if (tenantId != null) {
            coop = cooperativeRepository.findById(tenantId).orElse(null);
        }

        return SaleReceiptPdfGenerator.generateReceipt(purchase, coop);
    }
}
