package com.manager.coomanager.purchaseModule.services.impl;

import com.manager.coomanager.shared.domain.exceptions.ResourceNotFoundException;
import com.manager.coomanager.shared.domain.valueobjects.ExpirationDate;
import com.manager.coomanager.shared.domain.valueobjects.Quantity;
import com.manager.coomanager.purchaseModule.entities.InputProduct;
import com.manager.coomanager.purchaseModule.repositories.InputProductRepository;
import com.manager.coomanager.purchaseModule.dto.inputBatch.InputBatchDto;
import com.manager.coomanager.purchaseModule.dto.inputBatch.InputBatchInsertDto;
import com.manager.coomanager.purchaseModule.dto.inputBatch.InputBatchMinDto;
import com.manager.coomanager.purchaseModule.dto.inputBatch.InputBatchTableDto;
import com.manager.coomanager.purchaseModule.dto.inputBatch.InputBatchUpdateDto;
import com.manager.coomanager.purchaseModule.entities.InputBatch;
import com.manager.coomanager.purchaseModule.enums.ProductInventoryStatus;
import com.manager.coomanager.purchaseModule.repositories.InputBatchRepository;
import com.manager.coomanager.purchaseModule.services.interfaces.InputBatchService;
import com.manager.coomanager.purchaseModule.services.validator.BatchValidationStrategy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import com.manager.coomanager.infrastructure.multitenancy.TenantContextHolder;

@Service
public class InputBatchServiceImpl implements InputBatchService {

    private final InputBatchRepository batchRepository;

    private final InputProductRepository productRepository;

    private final List<BatchValidationStrategy> validationStrategies;

    public InputBatchServiceImpl(InputBatchRepository batchRepository, InputProductRepository productRepository,
            List<BatchValidationStrategy> validationStrategies) {
        this.batchRepository = batchRepository;
        this.productRepository = productRepository;
        this.validationStrategies = validationStrategies;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InputBatchMinDto> findAllByStatus() {
        Long tenantId = TenantContextHolder.getTenantId();
        List<InputBatch> list = tenantId != null
                ? batchRepository.findByCooperativeIdAndProductStatus(tenantId, ProductInventoryStatus.IN_STOCK)
                : batchRepository.findByProductStatus(ProductInventoryStatus.IN_STOCK);
        return list.stream().map(InputBatchMinDto::new).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InputBatchTableDto> searchBatches(int page, int size, String searchTerm, boolean onlyInStock) {
        Pageable pageable = PageRequest.of(page, size);
        Page<InputBatch> batchPage = batchRepository.searchBatches(searchTerm, onlyInStock, pageable);
        return batchPage.map(InputBatchTableDto::new);
    }

    @Override
    @Transactional(readOnly = true)
    public InputBatchDto findById(Long id) {
        InputBatch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote não encontrado"));
        return new InputBatchDto(batch);
    }

    @Override
    @Transactional
    public InputBatchDto insert(InputBatchInsertDto dto) {

        if (validationStrategies != null) {
            validationStrategies.forEach(strategy -> strategy.validate(dto));
        }

        InputProduct product = productRepository
                .findById(dto.inputProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Produto não cadastrado ou inativo"));

        Quantity quantity = new Quantity(new BigDecimal(dto.quantityValue()));
        com.manager.coomanager.shared.domain.valueobjects.Price cost = dto.costPrice() != null
                ? new com.manager.coomanager.shared.domain.valueobjects.Price(BigDecimal.valueOf(dto.costPrice()))
                : (product.getProductPrice() != null ? product.getProductPrice()
                        : new com.manager.coomanager.shared.domain.valueobjects.Price(BigDecimal.ZERO));

        InputBatch batch = new InputBatch(dto.batchCode(), quantity, product, quantity,
                new ExpirationDate(dto.expirationDate()), cost);

        batchRepository.save(batch);
        return new InputBatchDto(batch);
    }

    @Override
    @Transactional
    public InputBatchDto update(Long id, InputBatchUpdateDto dto) {
        InputBatch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote não encontrado"));

        if (dto.expirationDate() != null) {
            batch.updateExpirationDate(new ExpirationDate(dto.expirationDate()));
        }
        return new InputBatchDto(batchRepository.save(batch));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        InputBatch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote não encontrado"));

        batch.deactivateByUser();
        batchRepository.save(batch);
    }

    @Override
    @Transactional
    public void activate(Long id) {
        InputBatch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote não encontrado"));

        batch.activateByUser();
        batchRepository.save(batch);
    }
}
