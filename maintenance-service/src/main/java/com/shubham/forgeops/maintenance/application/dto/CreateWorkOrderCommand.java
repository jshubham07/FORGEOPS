package com.shubham.forgeops.maintenance.application.dto;

import com.shubham.forgeops.maintenance.domain.model.MaintenanceType;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderPriority;
import java.time.LocalDate;
import java.util.UUID;

public record CreateWorkOrderCommand(UUID assetId, MaintenanceType type, String description,
                                     WorkOrderPriority priority, LocalDate scheduledDate)
{
}
