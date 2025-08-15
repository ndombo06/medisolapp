package com.invenico.maas.members.dto.response;

import java.math.BigDecimal;

public record ClinicDashboardStatsDTO(
        long totalMembers,
        long activeMembers,
        BigDecimal totalAmount,
        long totalVisits
) {}
