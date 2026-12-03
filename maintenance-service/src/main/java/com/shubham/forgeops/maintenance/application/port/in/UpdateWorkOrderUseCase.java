package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.application.dto.UpdateWorkOrderCommand;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;

import java.util.UUID;

public interface UpdateWorkOrderUseCase
{
    WorkOrder execute(UUID workOrderId, UpdateWorkOrderCommand command, UUID actorId, String actorName);
}
