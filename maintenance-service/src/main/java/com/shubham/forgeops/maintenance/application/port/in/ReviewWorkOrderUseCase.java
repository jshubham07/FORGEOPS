package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import java.util.UUID;

public interface ReviewWorkOrderUseCase
{
    WorkOrder execute(UUID workOrderId, String notes, UUID managerId, String managerName, String correlationId);
}
