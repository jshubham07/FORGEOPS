package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import java.util.UUID;

public interface AssignWorkOrderUseCase
{
    WorkOrder execute(UUID workOrderId, UUID technicianId, UUID actorId, String actorName);
}
