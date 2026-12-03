package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.dto.CreateWorkOrderCommand;
import com.shubham.forgeops.maintenance.application.port.in.CreateWorkOrderUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.UUID;

@Service
public class CreateWorkOrderUseCaseImpl implements CreateWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final ReferenceRepositoryPort references;
    private final MaintenanceHistoryPort history;
    private final Clock clock;

    public CreateWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders, ReferenceRepositoryPort references,
                                      MaintenanceHistoryPort history, Clock clock)
    {
        this.workOrders = workOrders;
        this.references = references;
        this.history = history;
        this.clock = clock;
    }

    @Override
    @Transactional
    public WorkOrder execute(CreateWorkOrderCommand command, UUID actorId, String actorName, String correlationId)
    {
        var machine = references.findMachine(command.assetId())
                .orElseThrow(() -> new IllegalArgumentException("Machine is not available in the local asset directory yet."));
        if (!machine.isAvailableForWork()) throw new IllegalStateException("Inactive machines cannot receive work orders.");
        var now = clock.instant();
        long sequence = workOrders.nextWorkOrderNumber();
        var workOrder = new WorkOrder(UUID.randomUUID(), "WO-%06d".formatted(sequence), machine.id(),
                machine.machineId(), machine.name(), command.type(), command.description().trim(), command.priority(),
                null, null, command.scheduledDate(), null, null, null, null, null, null, null, null,
                WorkOrderStatus.CREATED, now, now);
        var saved = workOrders.save(workOrder);
        history.append(new WorkOrderActivity(UUID.randomUUID(), saved.id(), actorId, actorName, "CREATED", saved.description(), now));
        return saved;
    }
}
