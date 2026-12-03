package com.shubham.forgeops.maintenance.application.dto;

import com.shubham.forgeops.maintenance.domain.model.MaintenanceType;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderPriority;

import java.time.LocalDate;

public record UpdateWorkOrderCommand(MaintenanceType type, String description, WorkOrderPriority priority,
                                    LocalDate scheduledDate)
{
}
