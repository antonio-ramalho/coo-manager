package com.manager.coomanager.purchaseModule.services.util;

import com.manager.coomanager.cooperativeModule.entities.Cooperative;
import com.manager.coomanager.purchaseModule.entities.InputPurchase;
import com.manager.coomanager.purchaseModule.entities.InputPurchaseItem;
import com.manager.coomanager.purchaseModule.entities.PurchaseInstallment;
import com.manager.coomanager.shared.domain.pdf.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SaleReceiptPdfGenerator {

        private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        public static byte[] generateReceipt(InputPurchase purchase, Cooperative coop) {
                String coopName = coop != null ? coop.getLegalName() : "Cooperativa Agropecuária";
                String coopCnpj = coop != null && coop.getCnpj() != null ? coop.getCnpj().getCnpjNumber()
                                : "Não informado";
                String coopPhone = coop != null && coop.getPhone() != null ? coop.getPhone().getPhoneNumber() : "";

                DocumentParty issuer = new DocumentParty(
                                "Emissor",
                                coopName,
                                coopCnpj,
                                coopPhone,
                                "");

                String clientName = purchase.getPerson() != null ? purchase.getPerson().getLegalName() : "Consumidor";
                String clientDoc = purchase.getPerson() != null && purchase.getPerson().getDocumentNumber() != null
                                ? purchase.getPerson().getDocumentNumber()
                                : "Não informado";

                DocumentParty recipient = new DocumentParty(
                                "Cliente / Comprador",
                                clientName,
                                clientDoc,
                                "",
                                "");

                String receiptCode = purchase.getUuid() != null
                                ? purchase.getUuid().toString().replace("-", "").substring(0, 8).toUpperCase()
                                : "S/N";

                PrintableDocument.Builder builder = PrintableDocument.builder()
                                .documentTitle("Recibo de Venda e Termo de Retirada de Insumos")
                                .documentCode(receiptCode)
                                .emissionDate(purchase.getEmissionDate())
                                .statusDescription(purchase.getStatus() != null ? purchase.getStatus().getDescription()
                                                : "")
                                .issuer(issuer)
                                .recipient(recipient);

                if (purchase.getPaymentCondition() != null) {
                        builder.addMeta("Condição", purchase.getPaymentCondition().getDescription());
                }
                if (purchase.getPaymentMethod() != null) {
                        builder.addMeta("Meio de Pagamento", purchase.getPaymentMethod().getDescription());
                }

                List<DocumentColumn> itemColumns = List.of(
                                new DocumentColumn("Item / Produto", 40.0f, DocumentColumn.ColumnAlignment.LEFT),
                                new DocumentColumn("Lote", 20.0f, DocumentColumn.ColumnAlignment.LEFT),
                                new DocumentColumn("Qtd.", 15.0f, DocumentColumn.ColumnAlignment.CENTER),
                                new DocumentColumn("Unitário", 12.0f, DocumentColumn.ColumnAlignment.RIGHT),
                                new DocumentColumn("Total", 13.0f, DocumentColumn.ColumnAlignment.RIGHT));

                List<List<String>> itemRows = new ArrayList<>();
                if (purchase.getPurchaseItems() != null) {
                        for (InputPurchaseItem item : purchase.getPurchaseItems()) {
                                String prodName = (item.getInputBatch() != null
                                                && item.getInputBatch().getInputProduct() != null)
                                                                ? item.getInputBatch().getInputProduct()
                                                                                .getProductName()
                                                                : "Item";
                                String batchCode = item.getInputBatch() != null ? item.getInputBatch().getBatchCode()
                                                : "-";
                                String qty = item.getQuantity() != null
                                                ? String.format("%.2f", item.getQuantity().getAmount())
                                                : "0";
                                String unit = item.getAppliedPrice() != null
                                                ? String.format("R$ %.2f", item.getAppliedPrice().getValue())
                                                : "R$ 0,00";
                                String total = item.getTotalPrice() != null
                                                ? String.format("R$ %.2f", item.getTotalPrice().getValue())
                                                : "R$ 0,00";

                                itemRows.add(List.of(prodName, batchCode, qty, unit, total));
                        }
                }
                builder.addSection(new DocumentTableSection("Itens Retirados", itemColumns, itemRows));

                if (purchase.getInstallments() != null && !purchase.getInstallments().isEmpty()) {
                        List<DocumentColumn> instColumns = List.of(
                                        new DocumentColumn("Parcela", 25.0f, DocumentColumn.ColumnAlignment.LEFT),
                                        new DocumentColumn("Vencimento", 25.0f, DocumentColumn.ColumnAlignment.LEFT),
                                        new DocumentColumn("Data Pagamento", 25.0f,
                                                        DocumentColumn.ColumnAlignment.LEFT),
                                        new DocumentColumn("Valor", 25.0f, DocumentColumn.ColumnAlignment.RIGHT));

                        List<List<String>> instRows = new ArrayList<>();
                        for (PurchaseInstallment inst : purchase.getInstallments()) {
                                String num = "Parcela " + inst.getInstallmentNumber();
                                String due = inst.getDueDate() != null ? inst.getDueDate().format(DATE_FMT) : "-";
                                String payDate = inst.getPaymentDate() != null ? inst.getPaymentDate().format(DATE_FMT)
                                                : "Pendente";
                                String val = inst.getValue() != null
                                                ? String.format("R$ %.2f", inst.getValue().getValue())
                                                : "R$ 0,00";

                                instRows.add(List.of(num, due, payDate, val));
                        }
                        builder.addSection(new DocumentTableSection("Cronograma Financeiro de Parcelamento",
                                        instColumns, instRows));
                }

                String totalVal = purchase.getTotalValue() != null
                                ? String.format("R$ %.2f", purchase.getTotalValue().getValue())
                                : "R$ 0,00";
                builder.addSummaryEntry("Valor Total", totalVal, true);

                builder.termsOrNotes(
                                "Declaramos o recebimento dos insumos descritos acima em perfeitas condicoes, concordando com as condicoes de pagamento.");
                builder.addSignature("Responsável pela Emissão / Cooperativa", coopName);
                builder.addSignature("Comprador / Recebedor", clientName);

                return GenericPdfDocumentGenerator.generate(builder.build());
        }
}
