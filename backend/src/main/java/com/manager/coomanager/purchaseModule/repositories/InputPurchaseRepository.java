package com.manager.coomanager.purchaseModule.repositories;

import com.manager.coomanager.purchaseModule.entities.InputPurchase;
import com.manager.coomanager.purchaseModule.enums.PaymentStatus;
import com.manager.coomanager.purchaseModule.repositories.projections.TopSellingProductProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface InputPurchaseRepository extends JpaRepository<InputPurchase, Long> {

  List<InputPurchase> findAllByStatus(PaymentStatus status);

  @Query("""
          SELECT p.id AS productId,
                 p.productName AS productName,
                 SUM(item.quantity.amount) AS totalQuantitySold,
                 SUM(item.totalPrice.value) AS totalRevenue,
                 p.measureUnit AS measureUnit
          FROM InputPurchaseItem item
          JOIN item.inputPurchase purchase
          JOIN item.inputBatch batch
          JOIN batch.inputProduct p
          WHERE purchase.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
            AND purchase.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
            AND (:cooperativeId IS NULL OR purchase.cooperativeId = :cooperativeId)
            AND purchase.emissionDate >= :sinceDate
          GROUP BY p.id, p.productName, p.measureUnit
          ORDER BY SUM(item.totalPrice.value) DESC
      """)
  List<TopSellingProductProjection> findTopSellingProducts(
      @Param("cooperativeId") Long cooperativeId,
      @Param("sinceDate") LocalDateTime sinceDate,
      Pageable pageable);

  @Query("""
          SELECT p.id AS productId,
                 p.productName AS productName,
                 SUM(item.quantity.amount) AS totalQuantitySold,
                 SUM(item.totalPrice.value) AS totalRevenue,
                 p.measureUnit AS measureUnit
          FROM InputPurchaseItem item
          JOIN item.inputPurchase purchase
          JOIN item.inputBatch batch
          JOIN batch.inputProduct p
          WHERE purchase.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
            AND purchase.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
            AND (:cooperativeId IS NULL OR purchase.cooperativeId = :cooperativeId)
            AND purchase.emissionDate >= :sinceDate
            AND purchase.emissionDate <= :untilDate
          GROUP BY p.id, p.productName, p.measureUnit
          ORDER BY SUM(item.totalPrice.value) DESC
      """)
  List<TopSellingProductProjection> findTopSellingProductsBetween(
      @Param("cooperativeId") Long cooperativeId,
      @Param("sinceDate") LocalDateTime sinceDate,
      @Param("untilDate") LocalDateTime untilDate,
      Pageable pageable);

  @Query("""
          SELECT p.person.id AS clientId,
                 p.person.legalName AS clientName,
                 SUM(p.totalValue.value) AS totalPurchased,
                 COUNT(p.id) AS ordersCount
          FROM InputPurchase p
          WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
            AND p.emissionDate >= :sinceDate
          GROUP BY p.person.id, p.person.legalName
          ORDER BY SUM(p.totalValue.value) DESC
      """)
  List<com.manager.coomanager.purchaseModule.repositories.projections.TopClientProjection> findTopClients(
      @Param("cooperativeId") Long cooperativeId,
      @Param("sinceDate") LocalDateTime sinceDate,
      Pageable pageable);

  @Query("""
          SELECT p.person.id AS clientId,
                 p.person.legalName AS clientName,
                 SUM(p.totalValue.value) AS totalPurchased,
                 COUNT(p.id) AS ordersCount
          FROM InputPurchase p
          WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
            AND p.emissionDate >= :sinceDate
            AND p.emissionDate <= :untilDate
          GROUP BY p.person.id, p.person.legalName
          ORDER BY SUM(p.totalValue.value) DESC
      """)
  List<com.manager.coomanager.purchaseModule.repositories.projections.TopClientProjection> findTopClientsBetween(
      @Param("cooperativeId") Long cooperativeId,
      @Param("sinceDate") LocalDateTime sinceDate,
      @Param("untilDate") LocalDateTime untilDate,
      Pageable pageable);

  @Query("""
          SELECT COALESCE(SUM(p.totalValue.value), 0.0)
          FROM InputPurchase p
          WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.paymentCondition = com.manager.coomanager.purchaseModule.enums.PaymentCondition.IN_CASH
            AND p.status = com.manager.coomanager.purchaseModule.enums.PaymentStatus.PAID
            AND p.emissionDate >= :startDate
            AND p.emissionDate <= :endDate
      """)
  Double sumInCashPaidRevenueBetween(
      @Param("cooperativeId") Long cooperativeId,
      @Param("startDate") LocalDateTime startDate,
      @Param("endDate") LocalDateTime endDate);

  @Query("""
          SELECT COUNT(p)
          FROM InputPurchase p
          WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
            AND p.emissionDate >= :startDate
            AND p.emissionDate <= :endDate
      """)
  Long countOrdersBetween(
      @Param("cooperativeId") Long cooperativeId,
      @Param("startDate") LocalDateTime startDate,
      @Param("endDate") LocalDateTime endDate);

  @Query("""
          SELECT COALESCE(SUM(item.quantity.amount), 0.0)
          FROM InputPurchaseItem item
          JOIN item.inputPurchase p
          WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
            AND p.emissionDate >= :startDate
            AND p.emissionDate <= :endDate
      """)
  Double sumItemsQuantityBetween(
      @Param("cooperativeId") Long cooperativeId,
      @Param("startDate") LocalDateTime startDate,
      @Param("endDate") LocalDateTime endDate);

  @Query("""
          SELECT p FROM InputPurchase p
          WHERE p.status = com.manager.coomanager.purchaseModule.enums.PaymentStatus.PAID
            AND (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.emissionDate >= :sinceDate
          ORDER BY p.emissionDate ASC
      """)
  List<InputPurchase> findPaidPurchasesSince(
      @Param("cooperativeId") Long cooperativeId,
      @Param("sinceDate") LocalDateTime sinceDate);

  @Query("""
          SELECT p FROM InputPurchase p
          WHERE p.status = com.manager.coomanager.purchaseModule.enums.PaymentStatus.PAID
            AND (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.emissionDate >= :sinceDate
            AND p.emissionDate <= :untilDate
          ORDER BY p.emissionDate ASC
      """)
  List<InputPurchase> findPaidPurchasesBetween(
      @Param("cooperativeId") Long cooperativeId,
      @Param("sinceDate") LocalDateTime sinceDate,
      @Param("untilDate") LocalDateTime untilDate);

  @Query("""
          SELECT p.person.id AS clientId,
                 p.person.legalName AS clientName,
                 MAX(p.emissionDate) AS lastPurchaseDate,
                 COUNT(p.id) AS purchaseCount,
                 SUM(p.totalValue.value) AS totalSpent
          FROM InputPurchase p
          WHERE (:cooperativeId IS NULL OR p.cooperativeId = :cooperativeId)
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.CANCELED
            AND p.status <> com.manager.coomanager.purchaseModule.enums.PaymentStatus.REFUNDED
            AND p.emissionDate <= :untilDate
          GROUP BY p.person.id, p.person.legalName
      """)
  List<com.manager.coomanager.purchaseModule.repositories.projections.ClientPurchaseSummaryProjection> findClientPurchaseSummaries(
      @Param("cooperativeId") Long cooperativeId,
      @Param("untilDate") LocalDateTime untilDate);

  @Query(value = """
          SELECT DISTINCT p FROM InputPurchase p
          LEFT JOIN p.person person
          LEFT JOIN p.purchaseItems item
          LEFT JOIN item.inputBatch batch
          LEFT JOIN batch.inputProduct product
          WHERE (:searchTerm IS NULL OR :searchTerm = '' OR
                 (:codeTerm IS NOT NULL AND :codeTerm <> '' AND LOWER(CAST(p.uuid AS string)) LIKE LOWER(CONCAT('%', :codeTerm, '%'))) OR
                 LOWER(person.legalName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                 TREAT(person AS NaturalPerson).cpf.cpfNumber LIKE CONCAT('%', :searchTerm, '%') OR
                 TREAT(person AS JuridicPerson).cnpj.cnpjNumber LIKE CONCAT('%', :searchTerm, '%') OR
                 LOWER(product.productName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                 LOWER(product.productCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                 LOWER(batch.batchCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
          ORDER BY p.id DESC
      """, countQuery = """
          SELECT COUNT(DISTINCT p) FROM InputPurchase p
          LEFT JOIN p.person person
          LEFT JOIN p.purchaseItems item
          LEFT JOIN item.inputBatch batch
          LEFT JOIN batch.inputProduct product
          WHERE (:searchTerm IS NULL OR :searchTerm = '' OR
                 (:codeTerm IS NOT NULL AND :codeTerm <> '' AND LOWER(CAST(p.uuid AS string)) LIKE LOWER(CONCAT('%', :codeTerm, '%'))) OR
                 LOWER(person.legalName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                 TREAT(person AS NaturalPerson).cpf.cpfNumber LIKE CONCAT('%', :searchTerm, '%') OR
                 TREAT(person AS JuridicPerson).cnpj.cnpjNumber LIKE CONCAT('%', :searchTerm, '%') OR
                 LOWER(product.productName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                 LOWER(product.productCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR
                 LOWER(batch.batchCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
      """)
  Page<InputPurchase> searchPurchases(
      @Param("searchTerm") String searchTerm,
      @Param("codeTerm") String codeTerm,
      Pageable pageable);
}
