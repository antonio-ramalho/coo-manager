package com.manager.coomanager.purchaseModule.dto.dashboard;

public record TopClientDto(
        Long clientId,
        String clientName,
        Double totalPurchased,
        Long ordersCount,
        String abcClass
) {}
