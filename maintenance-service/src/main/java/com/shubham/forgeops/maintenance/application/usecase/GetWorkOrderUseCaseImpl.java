package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.GetWorkOrderUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.exception.WorkOrderNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class GetWorkOrderUseCaseImpl implements GetWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;

    public GetWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders)
    {
        this.workOrders = workOrders;
    }

    @Override
    public com.shubham.forgeops.maintenance.domain.model.WorkOrder execute(UUID workOrderId, UUID requestingUserId, boolean manager)
    {
        var workOrder = workOrders.findById(workOrderId).orElseThrow(WorkOrderNotFoundException::new);
        if (!manager && !requestingUserId.equals(workOrder.technicianId()))
            throw new AccessDeniedException("This work order is assigned to another technician.");
        return workOrder;
    }
}
