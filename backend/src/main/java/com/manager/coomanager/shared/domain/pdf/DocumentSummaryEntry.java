package com.manager.coomanager.shared.domain.pdf;

public record DocumentSummaryEntry(
        String label,
        String value,
        boolean isHighlight
) {}
