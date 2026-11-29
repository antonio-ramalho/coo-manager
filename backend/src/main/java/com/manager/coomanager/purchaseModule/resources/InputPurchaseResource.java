package com.manager.coomanager.purchaseModule.resources;

import com.manager.coomanager.purchaseModule.dto.inputPurchase.*;
import com.manager.coomanager.purchaseModule.services.interfaces.InputPurchaseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(value = "/purchase")
public class InputPurchaseResource {

    private final InputPurchaseService service;

    public InputPurchaseResource(InputPurchaseService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SALES_READ')")
    public ResponseEntity<List<InputPurchaseMinDto>> findAllByStatus() {
        List<InputPurchaseMinDto> list = service.findAllByStatus();
        return ResponseEntity.ok().body(list);
    }

    @GetMapping(value = "/paged")
    @PreAuthorize("hasAuthority('SALES_READ')")
    public ResponseEntity<Page<InputPurchaseTableDto>> findPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String searchTerm) {
        Page<InputPurchaseTableDto> result = service.searchPurchases(page, size, searchTerm);
        return ResponseEntity.ok().body(result);
    }

    @GetMapping(value = "/installments/alerts")
    @PreAuthorize("hasAuthority('SALES_READ')")
    public ResponseEntity<InstallmentAlertDto> getInstallmentAlerts(
            @RequestParam(defaultValue = "5") int days) {
        InstallmentAlertDto alerts = service.getInstallmentAlerts(days);
        return ResponseEntity.ok().body(alerts);
    }

    @GetMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('SALES_READ')")
    public ResponseEntity<InputPurchaseDto> findById(@PathVariable Long id) {
        InputPurchaseDto obj = service.findById(id);
        return ResponseEntity.ok().body(obj);
    }

    @GetMapping(value = "/{id}/print")
    @PreAuthorize("hasAuthority('SALES_READ')")
    public ResponseEntity<byte[]> printReceipt(@PathVariable Long id) {
        byte[] pdfBytes = service.generateReceiptPdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", "recibo-venda-" + id + ".pdf");
        headers.setContentLength(pdfBytes.length);
        return ResponseEntity.ok().headers(headers).body(pdfBytes);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SALES_WRITE')")
    public ResponseEntity<InputPurchaseDto> insert(@Valid @RequestBody InputPurchaseInsertDto dto) {
        InputPurchaseDto newPurchase = service.processPurchase(dto);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(newPurchase.id()).toUri();
        return ResponseEntity.created(uri).body(newPurchase);
    }

    @PatchMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('SALES_WRITE')")
    public ResponseEntity<InputPurchaseDto> registerPayment(@PathVariable Long id) {
        return ResponseEntity.ok().body(service.registerPayment(id));
    }

    @PatchMapping(value = "/{id}/installments/{installmentId}/pay")
    @PreAuthorize("hasAuthority('SALES_WRITE')")
    public ResponseEntity<InputPurchaseDto> payInstallment(
            @PathVariable Long id,
            @PathVariable Long installmentId,
            @RequestBody(required = false) PayInstallmentDto dto) {
        LocalDate paymentDate = (dto != null && dto.paymentDate() != null) ? dto.paymentDate() : LocalDate.now();
        InputPurchaseDto updated = service.payInstallment(id, installmentId, paymentDate);
        return ResponseEntity.ok().body(updated);
    }

    @PostMapping(value = "/{id}/refund")
    @PreAuthorize("hasAuthority('SALES_WRITE')")
    public ResponseEntity<InputPurchaseDto> refundPurchase(
            @PathVariable Long id,
            @Valid @RequestBody RefundPurchaseDto dto) {
        InputPurchaseDto refunded = service.refundPurchase(id, dto.reason());
        return ResponseEntity.ok().body(refunded);
    }

    @DeleteMapping(value = "/{id}")
    @PreAuthorize("hasAuthority('SALES_WRITE')")
    public ResponseEntity<Void> cancelPurchase(@PathVariable Long id) {
        service.cancelPurchase(id);
        return ResponseEntity.noContent().build();
    }
}
