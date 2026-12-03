package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.dto.UpdateWorkOrderCommand;
import com.shubham.forgeops.maintenance.application.port.in.UpdateWorkOrderUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.exception.WorkOrderNotFoundException;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Service
public class UpdateWorkOrderUseCaseImpl implements UpdateWorkOrderUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final MaintenanceHistoryPort history;
    private final Clock clock;

    public UpdateWorkOrderUseCaseImpl(MaintenanceRepositoryPort workOrders, MaintenanceHistoryPort history, Clock clock)
    {
        this.workOrders = workOrders;
        this.history = history;
        this.clock = clock;
    }

    @Override
    @Transactional
    public com.shubham.forgeops.maintenance.domain.model.WorkOrder execute(UUID workOrderId,
            UpdateWorkOrderCommand command, UUID actorId, String actorName)
    {
        var current = workOrders.findById(workOrderId)
                .orElseThrow(WorkOrderNotFoundException::new);
        if (!Objects.equals(command.scheduledDate(), current.scheduledDate()) && command.scheduledDate() != null
                && command.scheduledDate().isBefore(LocalDate.now(clock)))
            throw new IllegalArgumentException("A changed schedule date must be today or later.");
        var now = clock.instant();
        var saved = workOrders.save(current.updateDetails(command.type(), command.description(), command.priority(),
                command.scheduledDate(), now));
        history.append(new WorkOrderActivity(UUID.randomUUID(), saved.id(), actorId, actorName,
                "UPDATED", "Work order details updated", now));
        return saved;
    }
}
