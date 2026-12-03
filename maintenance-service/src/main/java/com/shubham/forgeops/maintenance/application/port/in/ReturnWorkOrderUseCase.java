package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import java.util.UUID;

public interface ReturnWorkOrderUseCase
{
    WorkOrder execute(UUID workOrderId, String explanation, UUID managerId, String managerName);
}
