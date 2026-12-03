package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.GetWorkOrderHistoryUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.in.GetWorkOrderUseCase;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class GetWorkOrderHistoryUseCaseImpl implements GetWorkOrderHistoryUseCase
{
    private final GetWorkOrderUseCase getWorkOrder;
    private final MaintenanceHistoryPort history;
    public GetWorkOrderHistoryUseCaseImpl(GetWorkOrderUseCase getWorkOrder, MaintenanceHistoryPort history)
    {
        this.getWorkOrder = getWorkOrder;
        this.history = history;
    }
    @Override
    public List<WorkOrderActivity> execute(UUID workOrderId, UUID requestingUserId, boolean manager)
    {
        getWorkOrder.execute(workOrderId, requestingUserId, manager);
        return history.history(workOrderId);
    }
}
