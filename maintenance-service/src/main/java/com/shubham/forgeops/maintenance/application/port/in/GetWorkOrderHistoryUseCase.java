package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import java.util.List;
import java.util.UUID;

public interface GetWorkOrderHistoryUseCase
{
    List<WorkOrderActivity> execute(UUID workOrderId, UUID requestingUserId, boolean manager);
}
