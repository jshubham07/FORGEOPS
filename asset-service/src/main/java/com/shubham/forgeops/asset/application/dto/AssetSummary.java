package com.shubham.forgeops.asset.application.dto;

public record AssetSummary(long totalMachines, long operationalMachines,
                           long underMaintenanceMachines, long inactiveMachines)
{
}
