package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.AssignWorkOrderUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.exception.WorkOrderNotFoundException;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.UUID;

@Service
public class AssignWorkOrderUseCaseImpl implements AssignWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final ReferenceRepositoryPort references;
    private final MaintenanceHistoryPort history;
    private final Clock clock;

    public AssignWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders, ReferenceRepositoryPort references,
                                      MaintenanceHistoryPort history, Clock clock)
    {
        this.workOrders = workOrders;
        this.references = references;
        this.history = history;
        this.clock = clock;
    }

    @Override
    @Transactional
    public com.shubham.forgeops.maintenance.domain.model.WorkOrder execute(UUID workOrderId, UUID technicianId,
                                                                           UUID actorId, String actorName)
    {
        var technician = references.findTechnician(technicianId)
                .orElseThrow(() -> new IllegalArgumentException("Technician is not available in the local user directory yet."));
        if (!technician.isAssignable()) throw new IllegalArgumentException("The selected user is not an active technician.");
        var current = workOrders.findById(workOrderId).orElseThrow(WorkOrderNotFoundException::new);
        var now = clock.instant();
        var saved = workOrders.save(current.assign(technician.id(), technician.displayName(), now));
        history.append(new WorkOrderActivity(UUID.randomUUID(), saved.id(), actorId, actorName,
                "ASSIGNED", technician.displayName(), now));
        return saved;
    }
}
