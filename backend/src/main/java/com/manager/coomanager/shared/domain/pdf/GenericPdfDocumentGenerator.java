package com.manager.coomanager.shared.domain.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GenericPdfDocumentGenerator {

    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Charset WIN_ANSI = Charset.forName("Windows-1252");

    private static final float PAGE_WIDTH = 595.0f; // A4 pt
    private static final float PAGE_HEIGHT = 842.0f;
    private static final float MARGIN_LEFT = 40.0f;
    private static final float MARGIN_RIGHT = 555.0f;
    private static final float CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT; // 515 pt

    public static byte[] generate(PrintableDocument doc) {
        try {
            ByteArrayOutputStream streamContent = new ByteArrayOutputStream();
            StringBuilder s = new StringBuilder();

            // 1. Cabeçalho Institucional (Emissor / Cooperativa)
            if (doc.issuer() != null) {
                s.append("BT\n");
                s.append("/F2 15 Tf\n");
                s.append("1 0 0 1 ").append(MARGIN_LEFT).append(" 802 Tm (")
                        .append(escape(doc.issuer().name().toUpperCase())).append(") Tj\n");
                s.append("/F1 9 Tf\n");
                String issuerDoc = doc.issuer().documentNumber() != null ? "CNPJ: " + doc.issuer().documentNumber()
                        : "";
                String issuerContact = doc.issuer().contactInfo() != null && !doc.issuer().contactInfo().isBlank()
                        ? "   Contato: " + doc.issuer().contactInfo()
                        : "";
                s.append("1 0 0 1 ").append(MARGIN_LEFT).append(" 788 Tm (").append(escape(issuerDoc + issuerContact))
                        .append(") Tj\n");
                s.append("ET\n");
            }

            // Linha divisória verde institucional (RGB: 0.09, 0.64, 0.29)
            s.append("q 1.5 w 0.09 0.64 0.29 RG ").append(MARGIN_LEFT).append(" 774 m ")
                    .append(MARGIN_RIGHT).append(" 774 l S Q\n");

            // 2. Título do Documento e Status
            s.append("BT\n");
            s.append("/F2 13 Tf\n");
            s.append("1 0 0 1 ").append(MARGIN_LEFT).append(" 752 Tm (")
                    .append(escape(doc.documentTitle().toUpperCase())).append(") Tj\n");

            s.append("/F1 9 Tf\n");
            String codeAndDate = "Código: " + doc.documentCode() + "   |   Emissão: "
                    + doc.emissionDate().format(DATETIME_FMT);
            if (doc.statusDescription() != null && !doc.statusDescription().isBlank()) {
                codeAndDate += "   |   Situação: " + doc.statusDescription();
            }
            s.append("1 0 0 1 ").append(MARGIN_LEFT).append(" 738 Tm (").append(escape(codeAndDate)).append(") Tj\n");
            s.append("ET\n");

            float currentY = 720.0f;

            // 3. Bloco de Destinatário / Partes
            if (doc.recipient() != null) {
                // Fundo suave com borda sutil
                s.append("q 0.97 0.98 0.98 rg ").append(MARGIN_LEFT).append(" ").append(currentY - 36).append(" ")
                        .append(CONTENT_WIDTH).append(" 40 re f 0.85 0.88 0.90 RG 0.5 w ")
                        .append(MARGIN_LEFT).append(" ").append(currentY - 36).append(" ")
                        .append(CONTENT_WIDTH).append(" 40 re S Q\n");

                s.append("BT\n");
                s.append("/F2 9 Tf\n");
                String partyRole = doc.recipient().roleLabel() != null ? doc.recipient().roleLabel().toUpperCase()
                        : "CLIENTE / DESTINATÁRIO";
                s.append("1 0 0 1 ").append(MARGIN_LEFT + 8).append(" ").append(currentY - 14).append(" Tm (")
                        .append(escape(partyRole)).append(": ").append(escape(doc.recipient().name())).append(") Tj\n");

                s.append("/F1 8.5 Tf\n");
                String docNum = doc.recipient().documentNumber() != null
                        ? "CPF/CNPJ: " + doc.recipient().documentNumber()
                        : "";
                String contact = doc.recipient().contactInfo() != null && !doc.recipient().contactInfo().isBlank()
                        ? "   |   " + doc.recipient().contactInfo()
                        : "";
                s.append("1 0 0 1 ").append(MARGIN_LEFT + 8).append(" ").append(currentY - 27).append(" Tm (")
                        .append(escape(docNum + contact)).append(") Tj\n");
                s.append("ET\n");

                currentY -= 48.0f;
            }

            // Metadados adicionais em grid inline
            if (!doc.metadata().isEmpty()) {
                s.append("BT\n/F1 8.5 Tf\n");
                StringBuilder metaLine = new StringBuilder();
                for (DocumentMetaField meta : doc.metadata()) {
                    if (!metaLine.isEmpty()) {
                        metaLine.append("   -   ");
                    }
                    metaLine.append(meta.label()).append(": ").append(meta.value());
                }
                s.append("1 0 0 1 ").append(MARGIN_LEFT).append(" ").append(currentY).append(" Tm (")
                        .append(escape(metaLine.toString())).append(") Tj\n");
                s.append("ET\n");
                currentY -= 18.0f;
            }

            // 4. Seções Tabulares
            for (DocumentTableSection section : doc.sections()) {
                currentY -= 8.0f;

                // Título da seção
                s.append("BT\n/F2 9.5 Tf\n");
                s.append("1 0 0 1 ").append(MARGIN_LEFT).append(" ").append(currentY).append(" Tm (")
                        .append(escape(section.sectionTitle().toUpperCase())).append(") Tj\nET\n");
                currentY -= 14.0f;

                float tableWidth = CONTENT_WIDTH;

                // Cabeçalho da tabela com fundo cinza suave
                s.append("q 0.93 0.94 0.95 rg ").append(MARGIN_LEFT).append(" ").append(currentY - 4).append(" ")
                        .append(tableWidth).append(" 16 re f Q\n");

                s.append("BT\n/F2 8 Tf\n");
                float colX = MARGIN_LEFT + 6;
                for (DocumentColumn col : section.columns()) {
                    float colWidth = tableWidth * (col.widthPercent() / 100.0f);
                    s.append("1 0 0 1 ").append(colX).append(" ").append(currentY).append(" Tm (")
                            .append(escape(col.header().toUpperCase())).append(") Tj\n");
                    colX += colWidth;
                }
                s.append("ET\n");
                currentY -= 16.0f;

                // Linhas da tabela com zebrado e posicionamento absoluto 'Tm'
                boolean zebra = false;
                for (List<String> row : section.rows()) {
                    if (currentY < 130) {
                        break; // Proteção de limite de página
                    }

                    if (zebra) {
                        s.append("q 0.97 0.98 0.99 rg ").append(MARGIN_LEFT).append(" ").append(currentY - 3)
                                .append(" ")
                                .append(tableWidth).append(" 14 re f Q\n");
                    }
                    zebra = !zebra;

                    s.append("BT\n/F1 8 Tf\n");
                    colX = MARGIN_LEFT + 6;
                    for (int i = 0; i < row.size() && i < section.columns().size(); i++) {
                        DocumentColumn col = section.columns().get(i);
                        float colWidth = tableWidth * (col.widthPercent() / 100.0f);
                        String val = row.get(i) != null ? row.get(i) : "";

                        // Alinhamento inteligente da célula
                        s.append("1 0 0 1 ").append(colX).append(" ").append(currentY).append(" Tm (")
                                .append(escape(val)).append(") Tj\n");
                        colX += colWidth;
                    }
                    s.append("ET\n");
                    currentY -= 14.0f;
                }
            }

            // 5. Sumário / Totais
            if (!doc.summaryEntries().isEmpty()) {
                currentY -= 8.0f;
                for (DocumentSummaryEntry entry : doc.summaryEntries()) {
                    s.append("BT\n");
                    if (entry.isHighlight()) {
                        s.append("/F2 10.5 Tf\n");
                        s.append("1 0 0 1 360 ").append(currentY).append(" Tm (")
                                .append(escape(entry.label().toUpperCase())).append(":) Tj\n");
                        s.append("1 0 0 1 470 ").append(currentY).append(" Tm (").append(escape(entry.value()))
                                .append(") Tj\n");
                    } else {
                        s.append("/F1 8.5 Tf\n");
                        s.append("1 0 0 1 360 ").append(currentY).append(" Tm (").append(escape(entry.label()))
                                .append(":) Tj\n");
                        s.append("1 0 0 1 470 ").append(currentY).append(" Tm (").append(escape(entry.value()))
                                .append(") Tj\n");
                    }
                    s.append("ET\n");
                    currentY -= 14.0f;
                }
            }

            // 6. Termos Legais ou Notas
            if (doc.termsOrNotes() != null && !doc.termsOrNotes().isBlank()) {
                currentY -= 8.0f;
                s.append("BT\n/F1 7.5 Tf\n");
                s.append("1 0 0 1 ").append(MARGIN_LEFT).append(" ").append(currentY).append(" Tm (")
                        .append(escape(doc.termsOrNotes())).append(") Tj\n");
                s.append("ET\n");
                currentY -= 18.0f;
            }

            // 7. Bloco de Assinaturas (alinhadas na base se houver)
            if (!doc.signatureFields().isEmpty()) {
                float sigY = Math.max(currentY - 24.0f, 65.0f);
                float availableWidth = CONTENT_WIDTH;
                int sigCount = doc.signatureFields().size();
                float sigWidth = (availableWidth - ((sigCount - 1) * 30.0f)) / sigCount;

                for (int i = 0; i < sigCount; i++) {
                    DocumentSignatureField sig = doc.signatureFields().get(i);
                    float startX = MARGIN_LEFT + (i * (sigWidth + 30.0f));
                    float endX = startX + sigWidth;

                    // Linha da assinatura
                    s.append("q 0.5 w 0.4 0.4 0.4 RG ").append(startX).append(" ").append(sigY).append(" m ")
                            .append(endX).append(" ").append(sigY).append(" l S Q\n");

                    s.append("BT\n/F2 7.5 Tf\n");
                    s.append("1 0 0 1 ").append(startX).append(" ").append(sigY - 11).append(" Tm (")
                            .append(escape(sig.roleLabel().toUpperCase())).append(") Tj\n");

                    s.append("/F1 7.5 Tf\n");
                    s.append("1 0 0 1 ").append(startX).append(" ").append(sigY - 21).append(" Tm (")
                            .append(escape(sig.signerName())).append(") Tj\n");
                    s.append("ET\n");
                }
            }

            // 8. Rodapé de Autenticidade Multi-tenant
            s.append("BT\n/F1 7 Tf\n");
            s.append("1 0 0 1 ").append(MARGIN_LEFT)
                    .append(" 25 Tm (Gerado eletronicamente pelo Sistema CooManager em ")
                    .append(LocalDateTime.now().format(DATETIME_FMT))
                    .append("   -   Autenticidade assegurada por chave multi-tenant) Tj\n");
            s.append("ET\n");

            // Converte todo o stream de texto utilizando Windows-1252 (WinAnsi)
            byte[] contentBytes = s.toString().getBytes(WIN_ANSI);
            streamContent.write(contentBytes);

            return assemblePdf(streamContent.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("Erro ao gerar PDF padronizado", e);
        }
    }

    private static byte[] assemblePdf(byte[] contentStream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Long> xrefOffsets = new ArrayList<>();

        out.write("%PDF-1.4\n".getBytes(StandardCharsets.US_ASCII));

        // 1 0 obj: Catalog
        xrefOffsets.add((long) out.size());
        out.write("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // 2 0 obj: Pages
        xrefOffsets.add((long) out.size());
        out.write("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // 3 0 obj: Page
        xrefOffsets.add((long) out.size());
        out.write(("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + (int) PAGE_WIDTH + " " + (int) PAGE_HEIGHT
                + "] " +
                "/Contents 6 0 R /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> >>\nendobj\n")
                .getBytes(StandardCharsets.US_ASCII));

        // 4 0 obj: Font Regular (Helvetica com WinAnsiEncoding para suportar acentos em
        // CP1252)
        xrefOffsets.add((long) out.size());
        out.write("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n"
                .getBytes(StandardCharsets.US_ASCII));

        // 5 0 obj: Font Bold (Helvetica-Bold com WinAnsiEncoding)
        xrefOffsets.add((long) out.size());
        out.write(
                "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n"
                        .getBytes(StandardCharsets.US_ASCII));

        // 6 0 obj: Content Stream
        xrefOffsets.add((long) out.size());
        out.write(
                ("6 0 obj\n<< /Length " + contentStream.length + " >>\nstream\n").getBytes(StandardCharsets.US_ASCII));
        out.write(contentStream);
        out.write("\nendstream\nendobj\n".getBytes(StandardCharsets.US_ASCII));

        // Tabela XRef
        long xrefPos = out.size();
        out.write("xref\n".getBytes(StandardCharsets.US_ASCII));
        out.write(("0 " + (xrefOffsets.size() + 1) + "\n").getBytes(StandardCharsets.US_ASCII));
        out.write("0000000000 65535 f \n".getBytes(StandardCharsets.US_ASCII));
        for (Long offset : xrefOffsets) {
            out.write(String.format("%010d 00000 n \n", offset).getBytes(StandardCharsets.US_ASCII));
        }

        // Trailer
        out.write(("trailer\n<< /Size " + (xrefOffsets.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefPos
                + "\n%%EOF\n").getBytes(StandardCharsets.US_ASCII));

        return out.toByteArray();
    }

    private static String escape(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '(' -> sb.append("\\(");
                case ')' -> sb.append("\\)");
                case '\r', '\n' -> sb.append(" ");
                case '\u2022' -> sb.append("-"); // bullet point
                case '\u2013', '\u2014' -> sb.append("-"); // en-dash, em-dash
                case '\u2018', '\u2019' -> sb.append("'"); // aspas simples curvas
                case '\u201C', '\u201D' -> sb.append("\""); // aspas duplas curvas
                default -> {
                    // Mantém qualquer caractere imprimível do Windows-1252 (inclui todo o alfabeto
                    // acentuado em pt-BR)
                    if (c >= 32 && c <= 255) {
                        sb.append(c);
                    } else if (c < 32) {
                        sb.append(" ");
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}
