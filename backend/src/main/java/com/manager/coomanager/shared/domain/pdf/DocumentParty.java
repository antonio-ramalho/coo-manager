package com.manager.coomanager.shared.domain.pdf;

public record DocumentParty(
        String roleLabel,
        String name,
        String documentNumber,
        String contactInfo,
        String address
) {}
