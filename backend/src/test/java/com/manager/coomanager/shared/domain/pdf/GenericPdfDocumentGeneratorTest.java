package com.manager.coomanager.shared.domain.pdf;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GenericPdfDocumentGeneratorTest {

    @Test
    @DisplayName("Deve gerar PDF 1.4 binario valido com caracteres acentuados em portugues preservados")
    void shouldGenerateValidPdfWithPortugueseAccents() {
        PrintableDocument doc = PrintableDocument.builder()
                .documentTitle("Recibo de Venda e Termo de Retirada de Insumos Agrícolas")
                .documentCode("4E74905B")
                .emissionDate(LocalDateTime.now())
                .statusDescription("Parcialmente Liquidado")
                .issuer(new DocumentParty(
                        "Cooperativa",
                        "Cooperativa Agropecuária Regional dos Produtores Rurais",
                        "12.345.678/0001-90",
                        "(11) 98765-4321",
                        "Zona Rural, S/N"
                ))
                .recipient(new DocumentParty(
                        "Comprador / Cooperado",
                        "João da Conceição & Filhos - Açúcar e Grãos",
                        "123.456.789-00",
                        "",
                        ""
                ))
                .addMeta("Condição", "Parcelado em 3x")
                .addMeta("Meio de Pagamento", "Cartão de Crédito")
                .addSection(new DocumentTableSection(
                        "Itens da Venda",
                        List.of(
                                new DocumentColumn("Produto / Insumo", 50.0f, DocumentColumn.ColumnAlignment.LEFT),
                                new DocumentColumn("Qtd.", 20.0f, DocumentColumn.ColumnAlignment.CENTER),
                                new DocumentColumn("Total", 30.0f, DocumentColumn.ColumnAlignment.RIGHT)
                        ),
                        List.of(
                                List.of("Adubo Orgânico Fosfatado", "10 un", "R$ 150,00"),
                                List.of("Semente de Soja Transgênica", "5 sc", "R$ 200,00")
                        )
                ))
                .addSummaryEntry("Subtotal", "R$ 350,00", false)
                .addSummaryEntry("Valor Total", "R$ 350,00", true)
                .termsOrNotes("Declaramos o recebimento dos insumos com padrão de germinação adequado.")
                .addSignature("Responsável Técnico", "Dr. Antônio Silveira")
                .addSignature("Cooperado Recebedor", "João da Conceição")
                .build();

        byte[] pdfBytes = GenericPdfDocumentGenerator.generate(doc);

        assertThat(pdfBytes).isNotNull();
        assertThat(pdfBytes.length).isGreaterThan(500);

        String pdfString = new String(pdfBytes, Charset.forName("Windows-1252"));

        // Header e Trailer
        assertThat(pdfString).startsWith("%PDF-1.4");
        assertThat(pdfString).contains("%%EOF");
        assertThat(pdfString).contains("/WinAnsiEncoding");

        // Valida que os acentos não foram transformados em '?' ou corrompidos
        assertThat(pdfString).contains("Agrícolas");
        assertThat(pdfString).contains("Agropecuária");
        assertThat(pdfString).contains("João da Conceição");
        assertThat(pdfString).contains("Açúcar");
        assertThat(pdfString).contains("Condição");
        assertThat(pdfString).contains("Orgânico");
        assertThat(pdfString).contains("Transgênica");

        // Valida que o posicionamento absoluto 'Tm' está presente
        assertThat(pdfString).contains("Tm");
    }
}
