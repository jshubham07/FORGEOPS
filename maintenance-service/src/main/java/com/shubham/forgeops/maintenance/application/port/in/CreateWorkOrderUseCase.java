package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.application.dto.CreateWorkOrderCommand;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import java.util.UUID;

public interface CreateWorkOrderUseCase
{
    WorkOrder execute(CreateWorkOrderCommand command, UUID actorId, String actorName, String correlationId);
}
