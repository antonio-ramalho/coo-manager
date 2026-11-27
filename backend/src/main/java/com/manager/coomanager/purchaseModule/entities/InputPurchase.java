package com.manager.coomanager.purchaseModule.entities;

import com.manager.coomanager.purchaseModule.enums.InstallmentStatus;
import com.manager.coomanager.purchaseModule.enums.PaymentCondition;
import com.manager.coomanager.purchaseModule.enums.PaymentMethod;
import com.manager.coomanager.purchaseModule.enums.PaymentStatus;
import com.manager.coomanager.shared.domain.entities.BaseReceipt;
import com.manager.coomanager.shared.domain.exceptions.DomainException;
import com.manager.coomanager.shared.domain.person.Person;
import com.manager.coomanager.shared.domain.valueobjects.Price;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_input_purchase")
@Getter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InputPurchase extends BaseReceipt<InputPurchaseItem> {

    @ManyToOne
    @JoinColumn(name = "person_id")
    private Person person;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 30)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_condition", length = 30)
    private PaymentCondition paymentCondition;

    @OneToMany(mappedBy = "inputPurchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InputPurchaseItem> purchaseItems = new ArrayList<>();

    @OneToMany(mappedBy = "inputPurchase", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("installmentNumber ASC")
    private List<PurchaseInstallment> installments = new ArrayList<>();

    public InputPurchase(Person person, PaymentMethod paymentMethod, PaymentCondition paymentCondition) {
        super();
        this.person = person;
        this.paymentMethod = paymentMethod != null ? paymentMethod : PaymentMethod.CASH;
        this.paymentCondition = paymentCondition != null ? paymentCondition : PaymentCondition.IN_CASH;
    }

    public InputPurchase(Person person) {
        this(person, PaymentMethod.CASH, PaymentCondition.IN_CASH);
    }

    public void setPaymentDetails(PaymentMethod paymentMethod, PaymentCondition paymentCondition) {
        this.paymentMethod = paymentMethod;
        this.paymentCondition = paymentCondition;
    }

    @Override
    public void addItem(InputPurchaseItem item) {
        checkIsPending();
        this.purchaseItems.add(item);
        this.totalValue = this.totalValue.add(item.getTotalPrice());
        item.getInputBatch().decreaseQuantity(item.getQuantity());
        item.linkToBaseReceipt(this);
    }

    private void checkIsPending() {
        this.status.validateCanModify();
    }

    public void generateInstallments(int count, LocalDate firstDueDate, int intervalDays, boolean immediatePayment) {
        this.installments.clear();
        BigDecimal total = this.totalValue.getValue();
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        int installmentCount = Math.max(1, count);
        LocalDate startDueDate = firstDueDate != null ? firstDueDate : LocalDate.now().plusDays(intervalDays > 0 ? intervalDays : 30);
        int stepDays = intervalDays > 0 ? intervalDays : 30;

        if (this.paymentCondition == PaymentCondition.IN_CASH) {
            InstallmentStatus initStatus = immediatePayment ? InstallmentStatus.PAID : InstallmentStatus.PENDING;
            PurchaseInstallment single = new PurchaseInstallment(
                    this,
                    1,
                    firstDueDate != null ? firstDueDate : LocalDate.now(),
                    new Price(total),
                    initStatus
            );
            if (initStatus == InstallmentStatus.PAID) {
                single.markAsPaid(LocalDate.now());
                this.status = PaymentStatus.PAID;
            }
            this.installments.add(single);
            return;
        }

        BigDecimal countBd = BigDecimal.valueOf(installmentCount);
        BigDecimal baseInstallmentValue = total.divide(countBd, 2, RoundingMode.FLOOR);
        BigDecimal remainder = total.subtract(baseInstallmentValue.multiply(countBd));

        for (int i = 1; i <= installmentCount; i++) {
            BigDecimal installmentValue = (i == 1) ? baseInstallmentValue.add(remainder) : baseInstallmentValue;
            LocalDate dueDate = (i == 1) ? startDueDate : startDueDate.plusDays((long) (i - 1) * stepDays);

            PurchaseInstallment installment = new PurchaseInstallment(
                    this,
                    i,
                    dueDate,
                    new Price(installmentValue),
                    InstallmentStatus.PENDING
            );
            this.installments.add(installment);
        }
    }

    public void payInstallment(Long installmentId, LocalDate paymentDate) {
        PurchaseInstallment target = this.installments.stream()
                .filter(inst -> inst.getId().equals(installmentId))
                .findFirst()
                .orElseThrow(() -> new DomainException("Parcela informada não pertence a esta venda."));

        target.markAsPaid(paymentDate);
        consolidatePaymentStatus();
    }

    public void consolidatePaymentStatus() {
        if (this.installments.isEmpty()) {
            return;
        }

        boolean allPaid = this.installments.stream().allMatch(inst -> inst.getStatus() == InstallmentStatus.PAID);
        boolean anyPaid = this.installments.stream().anyMatch(inst -> inst.getStatus() == InstallmentStatus.PAID);

        if (allPaid) {
            this.status = PaymentStatus.PAID;
        } else if (anyPaid) {
            this.status = PaymentStatus.PARTIALLY_PAID;
        } else {
            this.status = PaymentStatus.PENDING;
        }
    }

    public void cancelPurchase() {
        this.status.validateCanTransitionTo(PaymentStatus.CANCELED);
        this.status = PaymentStatus.CANCELED;

        for (InputPurchaseItem item : this.purchaseItems) {
            item.getInputBatch().increaseQuantity(item.getQuantity());
        }

        for (PurchaseInstallment inst : this.installments) {
            inst.cancel();
        }
    }

    public void refundPurchase(String reason) {
        if (this.status != PaymentStatus.PAID && this.status != PaymentStatus.PARTIALLY_PAID) {
            throw new DomainException("Apenas vendas pagas ou parcialmente pagas podem ser estornadas.");
        }
        if (reason == null || reason.trim().length() < 10) {
            throw new DomainException("Por favor, forneça uma justificativa detalhada para o estorno com no mínimo 10 caracteres.");
        }

        this.status.validateCanTransitionTo(PaymentStatus.REFUNDED);
        this.status = PaymentStatus.REFUNDED;

        for (InputPurchaseItem item : this.purchaseItems) {
            item.getInputBatch().increaseQuantity(item.getQuantity());
        }

        for (PurchaseInstallment inst : this.installments) {
            inst.cancel();
        }
    }
}
