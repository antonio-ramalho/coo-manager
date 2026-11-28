package com.manager.coomanager.purchaseModule.entities;

import com.manager.coomanager.shared.domain.valueobjects.ExpirationDate;
import com.manager.coomanager.shared.domain.valueobjects.Quantity;
import com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus;
import com.manager.coomanager.shared.domain.exceptions.DomainException;
import com.manager.coomanager.purchaseModule.exceptions.InsufficientStockException;
import com.manager.coomanager.shared.domain.entities.TenantEntity;
import org.hibernate.annotations.Filter;
import jakarta.persistence.*;
import lombok.*;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tb_input_batch")
@Filter(name = "tenantFilter", condition = "cooperative_id = :cooperativeId")
@Getter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class InputBatch extends TenantEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @EqualsAndHashCode.Include
    @Column(nullable = false, updatable = false, unique = true)
    private UUID uuid;

    @Setter
    @ManyToOne
    @JoinColumn(name = "input_product_id")
    private InputProduct inputProduct;

    @Enumerated(EnumType.STRING)
    private ProductInventoryStatus productStatus;

    @Embedded
    private ExpirationDate expirationDate;

    private LocalDate entryDate;

    @Embedded
    @AttributeOverride(name = "amount", column = @Column(name = "original_quantity"))
    private Quantity originalQuantity;

    @Embedded
    @AttributeOverride(name = "amount", column = @Column(name = "current_quantity"))
    private Quantity currentQuantity;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "cost_price"))
    private com.manager.coomanager.shared.domain.valueobjects.Price costPrice;

    @Column(length = 50)
    private String batchCode;

    private static final BigDecimal LOW_STOCK_THRESHOLD_PERCENTAGE = new BigDecimal("0.20");

    @OneToMany(mappedBy = "inputBatch")
    private List<InputPurchaseItem> inputPurchaseItems;

    public InputBatch(String batchCode, Quantity currentQuantity, InputProduct inputProduct,
            Quantity originalQuantity, ExpirationDate expirationDate, com.manager.coomanager.shared.domain.valueobjects.Price costPrice) {
        super();
        this.batchCode = batchCode;
        this.currentQuantity = currentQuantity;
        this.inputProduct = inputProduct;
        this.originalQuantity = originalQuantity;
        this.expirationDate = expirationDate;
        this.costPrice = costPrice;
        this.entryDate = LocalDate.now();
        this.uuid = UUID.randomUUID();
        if (this.getCooperativeId() == null && inputProduct != null && inputProduct.getCooperativeId() != null) {
            this.setCooperativeId(inputProduct.getCooperativeId());
        }
        updateStatusByStock();
    }

    public InputBatch(String batchCode, Quantity currentQuantity, InputProduct inputProduct,
            Quantity originalQuantity, ExpirationDate expirationDate) {
        this(batchCode, currentQuantity, inputProduct, originalQuantity, expirationDate,
                inputProduct != null ? inputProduct.getProductPrice() : null);
    }

    public InputBatch(Quantity currentQuantity, InputProduct inputProduct,
            Quantity originalQuantity, ExpirationDate expirationDate) {
        this(null, currentQuantity, inputProduct, originalQuantity, expirationDate,
                inputProduct != null ? inputProduct.getProductPrice() : null);
    }

    public com.manager.coomanager.shared.domain.valueobjects.Price resolveCostPrice() {
        if (this.costPrice != null && this.costPrice.getValue() != null) {
            return this.costPrice;
        }
        if (this.inputProduct != null && this.inputProduct.getProductPrice() != null) {
            return this.inputProduct.getProductPrice();
        }
        return new com.manager.coomanager.shared.domain.valueobjects.Price(BigDecimal.ZERO);
    }

    public void updateExpirationDate(@NonNull ExpirationDate newDate) {
        this.expirationDate = newDate;
    }

    public void checkStock(Quantity amount) {
        if (amount.compareTo(this.currentQuantity) > 0) {
            throw new InsufficientStockException("Existem apenas: " + currentQuantity + " em estoque!");
        }
    }

    public void deactivateByExpirationDate() {
        this.productStatus = ProductInventoryStatus.EXPIRED;
    }

    public void deactivateByUser() {
        this.productStatus = ProductInventoryStatus.INACTIVE;
    }

    public void activateByUser() {
        if (this.expirationDate != null && this.expirationDate.isExpired()) {
            throw new DomainException("Não é possível ativar um lote com data de validade vencida.");
        }
        updateStatusByStock();
    }

    public void updateStatusByStock() {
        if (currentQuantity == null || currentQuantity.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            this.productStatus = ProductInventoryStatus.OUT_OF_STOCK;
            return;
        }

        if (originalQuantity != null && originalQuantity.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal lowStockLimit = originalQuantity.getAmount().multiply(LOW_STOCK_THRESHOLD_PERCENTAGE);
            if (currentQuantity.getAmount().compareTo(lowStockLimit) <= 0) {
                this.productStatus = ProductInventoryStatus.LOW_STOCK;
                return;
            }
        }

        this.productStatus = ProductInventoryStatus.IN_STOCK;
    }

    public void decreaseQuantity(@NonNull Quantity amount) {
        if ((this.productStatus != ProductInventoryStatus.IN_STOCK
                && this.productStatus != ProductInventoryStatus.LOW_STOCK) ||
                this.expirationDate.isExpired()) {
            throw new DomainException("Lote vencido ou sem estoque.");
        }
        checkStock(amount);
        this.currentQuantity = this.currentQuantity.subtract(amount);
        updateStatusByStock();
    }

    public void increaseQuantity(@NonNull Quantity amount) {
        checkStock(amount);
        this.currentQuantity = this.currentQuantity.add(amount);
        updateStatusByStock();
    }

    public String resolveBatchCode() {
        if (this.batchCode != null && !this.batchCode.isBlank()) {
            return this.batchCode;
        }
        if (this.uuid != null) {
            return "LOT-" + this.uuid.toString().substring(0, 8).toUpperCase();
        }
        return "LOT-" + this.id;
    }
}