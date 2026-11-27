package com.manager.coomanager.shared.domain.pdf;

public record DocumentColumn(
        String header,
        float widthPercent,
        ColumnAlignment alignment
) {
    public enum ColumnAlignment {
        LEFT,
        CENTER,
        RIGHT
    }
}
