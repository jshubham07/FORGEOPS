package com.shubham.forgeops.auth.application.dto;

public record AdminDashboardSummary(
        long totalAccounts,
        long maintenanceManagers,
        long technicians,
        long inactiveAccounts
)
{

}
