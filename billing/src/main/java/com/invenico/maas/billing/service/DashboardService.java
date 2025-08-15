package com.invenico.maas.billing.service;

import com.invenico.maas.members.dto.response.AdminDashboardStatsDTO;
import com.invenico.maas.members.dto.response.ClinicDashboardStatsDTO;
import com.invenico.maas.members.dto.response.MemberDashboardStatsDTO;
import org.springframework.transaction.annotation.Transactional;

public interface DashboardService {
    @Transactional(readOnly = true)
    AdminDashboardStatsDTO getAdminDashboardStats();

    @Transactional(readOnly = true)
    ClinicDashboardStatsDTO getClinicDashboardStats(Long serviceProviderId);

    @Transactional(readOnly = true)
    MemberDashboardStatsDTO getMemberDashboardStats();
}
