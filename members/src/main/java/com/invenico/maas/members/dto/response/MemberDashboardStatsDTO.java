package com.invenico.maas.members.dto.response;

public interface MemberDashboardStatsDTO {
    Long getNumberOfDependants();
    Long getNumberOfVisits();
    Long getPendingInvoices();
}