package com.manager.coomanager.customerModule.services.interfaces;

import com.manager.coomanager.customerModule.dto.dashboard.CustomerDashboardDto;

public interface CustomerDashboardService {
    CustomerDashboardDto getDashboard(Integer month, Integer year);
}
