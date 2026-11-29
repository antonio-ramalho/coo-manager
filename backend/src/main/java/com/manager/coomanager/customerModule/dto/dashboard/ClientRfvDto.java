package com.manager.coomanager.customerModule.dto.dashboard;

public record ClientRfvDto(
        Long clientId,
        String clientName,
        Long recencyDays,
        Long frequency,
        Double monetary,
        String cluster,
        String clusterLabel
) {}
