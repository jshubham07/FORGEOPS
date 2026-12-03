package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.dto.WorkSubmissionCommand;
import com.shubham.forgeops.maintenance.application.port.in.SubmitWorkOrderUseCase;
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
public class SubmitWorkOrderUseCaseImpl implements SubmitWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final MaintenanceHistoryPort history;
    private final ReferenceRepositoryPort references;
    private final Clock clock;

    public SubmitWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders, MaintenanceHistoryPort history,
                                      ReferenceRepositoryPort references, Clock clock)
    {
        this.workOrders = workOrders;
        this.history = history;
        this.references = references;
        this.clock = clock;
    }

    @Override
    @Transactional
    public com.shubham.forgeops.maintenance.domain.model.WorkOrder execute(UUID workOrderId, WorkSubmissionCommand command)
    {
        var technician = references.findTechnician(command.technicianId())
                .orElseThrow(() -> new IllegalStateException("Technician account is no longer available."));
        if (!technician.isAssignable()) throw new IllegalStateException("Only an active technician can submit this work.");
        var current = workOrders.findById(workOrderId).orElseThrow(WorkOrderNotFoundException::new);
        var now = clock.instant();
        var saved = workOrders.save(current.submit(command.technicianId(), command.workPerformed(),
                command.sparePartsUsed(), command.labourHours(), command.maintenanceCost(), command.notes(), now));
        history.append(new WorkOrderActivity(UUID.randomUUID(), saved.id(), command.technicianId(),
                command.technicianName(), "SUBMITTED_FOR_REVIEW", command.notes(), now));
        return saved;
    }
}
