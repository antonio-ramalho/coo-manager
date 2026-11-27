package com.manager.coomanager.purchaseModule.repositories;

import com.manager.coomanager.purchaseModule.entities.PurchaseInstallment;
import com.manager.coomanager.purchaseModule.enums.InstallmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PurchaseInstallmentRepository extends JpaRepository<PurchaseInstallment, Long> {

    List<PurchaseInstallment> findByInputPurchaseIdOrderByInstallmentNumberAsc(Long purchaseId);

    @Query("""
        SELECT i FROM PurchaseInstallment i
        JOIN FETCH i.inputPurchase p
        JOIN FETCH p.person person
        WHERE (:cooperativeId IS NULL OR i.cooperativeId = :cooperativeId)
          AND i.status = com.manager.coomanager.purchaseModule.enums.InstallmentStatus.PENDING
          AND i.dueDate >= :today
          AND i.dueDate <= :targetDate
        ORDER BY i.dueDate ASC
    """)
    List<PurchaseInstallment> findUpcomingInstallments(
            @Param("cooperativeId") Long cooperativeId,
            @Param("today") LocalDate today,
            @Param("targetDate") LocalDate targetDate
    );

    @Query("""
        SELECT i FROM PurchaseInstallment i
        JOIN FETCH i.inputPurchase p
        JOIN FETCH p.person person
        WHERE (:cooperativeId IS NULL OR i.cooperativeId = :cooperativeId)
          AND (i.status = com.manager.coomanager.purchaseModule.enums.InstallmentStatus.PENDING OR i.status = com.manager.coomanager.purchaseModule.enums.InstallmentStatus.OVERDUE)
          AND i.dueDate < :today
        ORDER BY i.dueDate ASC
    """)
    List<PurchaseInstallment> findOverdueInstallments(
            @Param("cooperativeId") Long cooperativeId,
            @Param("today") LocalDate today
    );
}
