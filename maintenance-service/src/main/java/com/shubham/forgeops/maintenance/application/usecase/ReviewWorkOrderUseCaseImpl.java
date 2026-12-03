package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.ReviewWorkOrderUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceOutboxPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.exception.WorkOrderNotFoundException;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.UUID;

@Service
public class ReviewWorkOrderUseCaseImpl implements ReviewWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final MaintenanceHistoryPort history;
    private final MaintenanceOutboxPort outbox;
    private final Clock clock;

    public ReviewWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders, MaintenanceHistoryPort history,
                                      MaintenanceOutboxPort outbox, Clock clock)
    {
        this.workOrders = workOrders;
        this.history = history;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    @Transactional
    public com.shubham.forgeops.maintenance.domain.model.WorkOrder execute(UUID workOrderId, String notes,
                                                                           UUID managerId, String managerName,
                                                                           String correlationId)
    {
        var current = workOrders.findById(workOrderId).orElseThrow(WorkOrderNotFoundException::new);
        var now = clock.instant();
        var saved = workOrders.save(current.approve(notes, now));
        history.append(new WorkOrderActivity(UUID.randomUUID(), saved.id(), managerId, managerName,
                "APPROVED_AND_COMPLETED", notes, now));
        outbox.enqueueCompleted(saved, correlationId);
        return saved;
    }
}
