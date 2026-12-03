package com.shubham.forgeops.maintenance.application.dto;

import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import com.shubham.forgeops.maintenance.application.dto.PageSpec;
import java.util.UUID;

public record WorkOrderSearch(WorkOrderStatus status, UUID technicianId, String query, PageSpec page)
{
}
