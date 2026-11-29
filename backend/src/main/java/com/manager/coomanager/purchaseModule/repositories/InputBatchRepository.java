package com.manager.coomanager.purchaseModule.repositories;

import com.manager.coomanager.purchaseModule.entities.InputBatch;
import com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface InputBatchRepository extends JpaRepository<InputBatch, Long> {

        List<InputBatch> findByProductStatus(ProductInventoryStatus status);

        List<InputBatch> findByCooperativeIdAndProductStatus(Long cooperativeId, ProductInventoryStatus status);

        @Query("""
                            SELECT COALESCE(SUM(b.currentQuantity.amount * b.inputProduct.productPrice.value), 0)
                            FROM InputBatch b
                            WHERE (:cooperativeId IS NULL OR b.cooperativeId = :cooperativeId)
                              AND b.productStatus IN (
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.IN_STOCK,
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.LOW_STOCK
                            )
                        """)
        BigDecimal calculateTotalStockValue(@Param("cooperativeId") Long cooperativeId);

        @Query("""
                            SELECT COUNT(b) FROM InputBatch b
                            WHERE (:cooperativeId IS NULL OR b.cooperativeId = :cooperativeId)
                              AND b.productStatus = :status
                        """)
        long countByProductStatus(
                        @Param("cooperativeId") Long cooperativeId,
                        @Param("status") ProductInventoryStatus status);

        @Query("""
                            SELECT b FROM InputBatch b
                            WHERE (:cooperativeId IS NULL OR b.cooperativeId = :cooperativeId)
                              AND b.productStatus IN (
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.IN_STOCK,
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.LOW_STOCK
                            )
                            AND b.expirationDate.value BETWEEN :startDate AND :endDate
                            ORDER BY b.expirationDate.value ASC
                        """)
        List<InputBatch> findExpiringBatches(
                        @Param("cooperativeId") Long cooperativeId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        @Query("""
                            SELECT b FROM InputBatch b
                            WHERE (:cooperativeId IS NULL OR b.cooperativeId = :cooperativeId)
                              AND b.productStatus <> com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.INACTIVE
                              AND b.currentQuantity.amount > 0
                              AND b.expirationDate.value >= :startDate
                              AND b.expirationDate.value < :cutoffDate
                            ORDER BY b.expirationDate.value DESC
                        """)
        List<InputBatch> findExpiredBatches(
                        @Param("cooperativeId") Long cooperativeId,
                        @Param("startDate") LocalDate startDate,
                        @Param("cutoffDate") LocalDate cutoffDate);

        @Query("""
                            SELECT b FROM InputBatch b
                            WHERE b.productStatus IN (
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.IN_STOCK,
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.LOW_STOCK,
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.OUT_OF_STOCK
                            )
                            AND b.expirationDate.value < :today
                        """)
        List<InputBatch> findUnmarkedExpiredBatches(@Param("today") LocalDate today);

        @Query("""
                            SELECT COALESCE(SUM(b.currentQuantity.amount * COALESCE(b.costPrice.value, b.inputProduct.productPrice.value)), 0)
                            FROM InputBatch b
                            WHERE (:cooperativeId IS NULL OR b.cooperativeId = :cooperativeId)
                              AND b.productStatus IN (
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.IN_STOCK,
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.LOW_STOCK
                            )
                        """)
        BigDecimal calculateTotalCostStockValue(@Param("cooperativeId") Long cooperativeId);

        @Query("""
                            SELECT COALESCE(SUM(b.currentQuantity.amount * COALESCE(b.costPrice.value, b.inputProduct.productPrice.value)), 0)
                            FROM InputBatch b
                            WHERE (:cooperativeId IS NULL OR b.cooperativeId = :cooperativeId)
                              AND b.currentQuantity.amount > 0
                              AND (b.productStatus = com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.EXPIRED
                                   OR b.expirationDate.value < :cutoffDate)
                              AND b.expirationDate.value >= :startDate
                              AND b.expirationDate.value < :cutoffDate
                        """)
        BigDecimal calculateTotalLossValue(
                        @Param("cooperativeId") Long cooperativeId,
                        @Param("startDate") LocalDate startDate,
                        @Param("cutoffDate") LocalDate cutoffDate);

        @Query("""
                            SELECT COALESCE(SUM(b.currentQuantity.amount), 0)
                            FROM InputBatch b
                            WHERE (:cooperativeId IS NULL OR b.cooperativeId = :cooperativeId)
                              AND b.productStatus IN (
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.IN_STOCK,
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.LOW_STOCK
                            )
                        """)
        BigDecimal calculateTotalPhysicalStockQuantity(@Param("cooperativeId") Long cooperativeId);

        @Query("""
                            SELECT COALESCE(SUM(item.quantity.amount * COALESCE(batch.costPrice.value, batch.inputProduct.productPrice.value)), 0.0)
                            FROM InputPurchaseItem item
                            JOIN item.inputPurchase p
                            JOIN item.inputBatch batch
                            WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
                              AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
                              AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
                              AND p.emissionDate >= :startDate
                              AND p.emissionDate <= :endDate
                        """)
        Double calculateCostOfGoodsSoldBetween(
                        @Param("cooperativeId") Long cooperativeId,
                        @Param("startDate") java.time.LocalDateTime startDate,
                        @Param("endDate") java.time.LocalDateTime endDate);

        @Query("""
                            SELECT COALESCE(SUM(item.quantity.amount) / 90.0, 0.0)
                            FROM InputPurchaseItem item
                            JOIN item.inputPurchase p
                            WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
                              AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
                              AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
                              AND p.emissionDate >= :sinceDate
                              AND p.emissionDate <= :untilDate
                        """)
        Double calculateAverageDailySalesQuantity(
                        @Param("cooperativeId") Long cooperativeId,
                        @Param("sinceDate") java.time.LocalDateTime sinceDate,
                        @Param("untilDate") java.time.LocalDateTime untilDate);

        @Query("""
                            SELECT b FROM InputBatch b
                            WHERE (:onlyInStock = false OR b.productStatus IN (
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.IN_STOCK,
                                com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus.LOW_STOCK
                            ))
                            AND (:searchTerm IS NULL OR :searchTerm = '' OR
                                 LOWER(b.batchCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                                 LOWER(b.inputProduct.productName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                                 LOWER(b.inputProduct.productCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
                            ORDER BY b.id DESC
                        """)
        Page<InputBatch> searchBatches(
                        @Param("searchTerm") String searchTerm,
                        @Param("onlyInStock") boolean onlyInStock,
                        Pageable pageable);
}
