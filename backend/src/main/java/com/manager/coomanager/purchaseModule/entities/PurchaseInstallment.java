package com.manager.coomanager.purchaseModule.entities;

import com.manager.coomanager.purchaseModule.enums.InstallmentStatus;
import com.manager.coomanager.shared.domain.entities.TenantEntity;
import com.manager.coomanager.shared.domain.exceptions.DomainException;
import com.manager.coomanager.shared.domain.valueobjects.Price;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.time.LocalDate;

@Entity
@Table(name = "tb_purchase_installment")
@Getter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class PurchaseInstallment extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_id", nullable = false)
    private InputPurchase inputPurchase;

    @Column(name = "installment_number", nullable = false)
    private Integer installmentNumber;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Embedded
    private Price value;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InstallmentStatus status;

    public PurchaseInstallment(InputPurchase inputPurchase, Integer installmentNumber, LocalDate dueDate, Price value, InstallmentStatus status) {
        super();
        this.inputPurchase = inputPurchase;
        this.installmentNumber = installmentNumber;
        this.dueDate = dueDate;
        this.value = value;
        this.status = status != null ? status : InstallmentStatus.PENDING;
    }

    public void markAsPaid(LocalDate paidAt) {
        if (this.status == InstallmentStatus.PAID) {
            throw new DomainException("Esta parcela já se encontra liquidada.");
        }
        if (this.status == InstallmentStatus.CANCELED) {
            throw new DomainException("Não é possível liquidar uma parcela cancelada.");
        }
        this.status = InstallmentStatus.PAID;
        this.paymentDate = paidAt != null ? paidAt : LocalDate.now();
    }

    public void cancel() {
        if (this.status != InstallmentStatus.PAID) {
            this.status = InstallmentStatus.CANCELED;
        }
    }

    public void checkOverdue() {
        if (this.status == InstallmentStatus.PENDING && this.dueDate.isBefore(LocalDate.now())) {
            this.status = InstallmentStatus.OVERDUE;
        }
    }
}
