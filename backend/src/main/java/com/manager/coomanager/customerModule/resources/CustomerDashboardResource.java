package com.manager.coomanager.customerModule.resources;

import com.manager.coomanager.customerModule.dto.dashboard.CustomerDashboardDto;
import com.manager.coomanager.customerModule.services.interfaces.CustomerDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/clients/dashboard")
public class CustomerDashboardResource {

    private final CustomerDashboardService dashboardService;

    public CustomerDashboardResource(CustomerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CLIENT_READ')")
    public ResponseEntity<CustomerDashboardDto> getDashboard(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year) {
        CustomerDashboardDto dto = dashboardService.getDashboard(month, year);
        return ResponseEntity.ok(dto);
    }
}
