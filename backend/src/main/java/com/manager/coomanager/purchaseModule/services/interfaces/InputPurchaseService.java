package com.manager.coomanager.purchaseModule.services.interfaces;

import com.manager.coomanager.purchaseModule.dto.inputPurchase.*;
import org.springframework.data.domain.Page;
import java.time.LocalDate;
import java.util.List;

public interface InputPurchaseService {

    List<InputPurchaseMinDto> findAllByStatus();

    Page<InputPurchaseTableDto> searchPurchases(int page, int size, String searchTerm);

    InputPurchaseDto findById(Long id);

    InputPurchaseDto processPurchase(InputPurchaseInsertDto dto);

    InputPurchaseDto registerPayment(Long id);

    void cancelPurchase(Long id);

    InputPurchaseDto payInstallment(Long purchaseId, Long installmentId, LocalDate paymentDate);

    InputPurchaseDto refundPurchase(Long purchaseId, String reason);

    InstallmentAlertDto getInstallmentAlerts(int days);

    byte[] generateReceiptPdf(Long purchaseId);
}
