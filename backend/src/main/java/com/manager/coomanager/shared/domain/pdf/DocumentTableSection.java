package com.manager.coomanager.shared.domain.pdf;

import java.util.List;

public record DocumentTableSection(
        String sectionTitle,
        List<DocumentColumn> columns,
        List<List<String>> rows
) {}
