package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import java.util.UUID;

public interface StartWorkOrderUseCase
{
    WorkOrder execute(UUID workOrderId, UUID technicianId, String technicianName, String correlationId);
}
