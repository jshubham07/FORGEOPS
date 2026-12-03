package com.shubham.forgeops.maintenance.web.dto.request;

import com.shubham.forgeops.maintenance.domain.model.MaintenanceType;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateWorkOrderRequest(@NotNull MaintenanceType type,
                                    @NotBlank @Size(min = 4, max = 3000) String description,
                                    @NotNull WorkOrderPriority priority,
                                    LocalDate scheduledDate)
{
}
