package com.invenico.maas.members.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AdminDashboardStatsDTO {
    private long totalMembers;
    private long totalAgents;
    private long totalClinics;
    private long totalVendors;
}