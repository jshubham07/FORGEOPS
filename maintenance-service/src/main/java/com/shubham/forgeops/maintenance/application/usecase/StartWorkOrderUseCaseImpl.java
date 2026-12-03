package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.StartWorkOrderUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceOutboxPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.exception.WorkOrderNotFoundException;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.UUID;

@Service
public class StartWorkOrderUseCaseImpl implements StartWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final MaintenanceHistoryPort history;
    private final MaintenanceOutboxPort outbox;
    private final ReferenceRepositoryPort references;
    private final Clock clock;

    public StartWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders, MaintenanceHistoryPort history,
                                     MaintenanceOutboxPort outbox, ReferenceRepositoryPort references, Clock clock)
    {
        this.workOrders = workOrders;
        this.history = history;
        this.outbox = outbox;
        this.references = references;
        this.clock = clock;
    }

    @Override
    @Transactional
    public com.shubham.forgeops.maintenance.domain.model.WorkOrder execute(UUID workOrderId, UUID technicianId,
                                                                           String technicianName, String correlationId)
    {
        var technician = references.findTechnician(technicianId)
                .orElseThrow(() -> new IllegalStateException("Technician account is no longer available."));
        if (!technician.isAssignable()) throw new IllegalStateException("Only an active technician can start this work order.");
        var current = workOrders.findById(workOrderId).orElseThrow(WorkOrderNotFoundException::new);
        var now = clock.instant();
        var saved = workOrders.save(current.start(technicianId, now));
        history.append(new WorkOrderActivity(UUID.randomUUID(), saved.id(), technicianId, technicianName, "STARTED", null, now));
        outbox.enqueueStarted(saved, correlationId);
        return saved;
    }
}
