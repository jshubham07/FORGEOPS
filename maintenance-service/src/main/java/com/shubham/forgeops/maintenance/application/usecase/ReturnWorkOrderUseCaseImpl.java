package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.ReturnWorkOrderUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.exception.WorkOrderNotFoundException;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.UUID;

@Service
public class ReturnWorkOrderUseCaseImpl implements ReturnWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final MaintenanceHistoryPort history;
    private final Clock clock;

    public ReturnWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders, MaintenanceHistoryPort history, Clock clock)
    {
        this.workOrders = workOrders;
        this.history = history;
        this.clock = clock;
    }

    @Override
    @Transactional
    public com.shubham.forgeops.maintenance.domain.model.WorkOrder execute(UUID workOrderId, String explanation,
                                                                           UUID managerId, String managerName)
    {
        var current = workOrders.findById(workOrderId).orElseThrow(WorkOrderNotFoundException::new);
        var now = clock.instant();
        var saved = workOrders.save(current.returnForRework(explanation, now));
        history.append(new WorkOrderActivity(UUID.randomUUID(), saved.id(), managerId, managerName,
                "RETURNED_FOR_REWORK", explanation, now));
        return saved;
    }
}
