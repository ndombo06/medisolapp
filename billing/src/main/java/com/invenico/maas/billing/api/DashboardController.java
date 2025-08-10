package com.invenico.maas.billing.api;

import com.invenico.maas.members.dto.response.AdminDashboardStatsDTO;
import com.invenico.maas.members.dto.response.ClinicDashboardStatsDTO;
import com.invenico.maas.members.dto.response.MemberDashboardStatsDTO;
import com.invenico.maas.billing.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/v1/dashboard/admin")
    public AdminDashboardStatsDTO getAdminDashboard() {
        return dashboardService.getAdminDashboardStats();
    }

    @GetMapping("/v1/dashboard/service-providers/{serviceProviderId}")
    public ClinicDashboardStatsDTO getClinicDashboard(@PathVariable Long serviceProviderId) {
        return dashboardService.getClinicDashboardStats(serviceProviderId);
    }

    @GetMapping("/v1/dashboard/members")
    public MemberDashboardStatsDTO getMemberDashboard() {
        return dashboardService.getMemberDashboardStats();
    }


}
