package com.manager.coomanager.shared.domain.pdf;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record PrintableDocument(
        String documentTitle,
        String documentCode,
        LocalDateTime emissionDate,
        String statusDescription,
        DocumentParty issuer,
        DocumentParty recipient,
        List<DocumentMetaField> metadata,
        List<DocumentTableSection> sections,
        List<DocumentSummaryEntry> summaryEntries,
        List<DocumentSignatureField> signatureFields,
        String termsOrNotes) {
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String documentTitle = "DOCUMENTO OFICIAL";
        private String documentCode = "";
        private LocalDateTime emissionDate = LocalDateTime.now();
        private String statusDescription = "";
        private DocumentParty issuer;
        private DocumentParty recipient;
        private final List<DocumentMetaField> metadata = new ArrayList<>();
        private final List<DocumentTableSection> sections = new ArrayList<>();
        private final List<DocumentSummaryEntry> summaryEntries = new ArrayList<>();
        private final List<DocumentSignatureField> signatureFields = new ArrayList<>();
        private String termsOrNotes = "";

        public Builder documentTitle(String title) {
            this.documentTitle = title;
            return this;
        }

        public Builder documentCode(String code) {
            this.documentCode = code;
            return this;
        }

        public Builder emissionDate(LocalDateTime date) {
            this.emissionDate = date;
            return this;
        }

        public Builder statusDescription(String status) {
            this.statusDescription = status;
            return this;
        }

        public Builder issuer(DocumentParty party) {
            this.issuer = party;
            return this;
        }

        public Builder recipient(DocumentParty party) {
            this.recipient = party;
            return this;
        }

        public Builder addMeta(String label, String value) {
            if (value != null && !value.isBlank()) {
                this.metadata.add(new DocumentMetaField(label, value));
            }
            return this;
        }

        public Builder addSection(DocumentTableSection section) {
            this.sections.add(section);
            return this;
        }

        public Builder addSummaryEntry(String label, String value, boolean isHighlight) {
            this.summaryEntries.add(new DocumentSummaryEntry(label, value, isHighlight));
            return this;
        }

        public Builder addSignature(String role, String name) {
            this.signatureFields.add(new DocumentSignatureField(role, name));
            return this;
        }

        public Builder termsOrNotes(String notes) {
            this.termsOrNotes = notes;
            return this;
        }

        public PrintableDocument build() {
            return new PrintableDocument(
                    documentTitle,
                    documentCode,
                    emissionDate,
                    statusDescription,
                    issuer,
                    recipient,
                    List.copyOf(metadata),
                    List.copyOf(sections),
                    List.copyOf(summaryEntries),
                    List.copyOf(signatureFields),
                    termsOrNotes);
        }
    }
}
