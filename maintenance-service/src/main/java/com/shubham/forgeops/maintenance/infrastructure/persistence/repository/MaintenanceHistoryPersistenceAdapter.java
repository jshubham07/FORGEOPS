package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.WorkOrderActivityJpaEntity;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.UUID;

@Component
public class MaintenanceHistoryPersistenceAdapter implements MaintenanceHistoryPort
{
    private final WorkOrderActivityJpaRepository repository;
    public MaintenanceHistoryPersistenceAdapter(WorkOrderActivityJpaRepository repository)
    {
        this.repository = repository;
    }
    @Override
    public void append(WorkOrderActivity activity)
    {
        repository.save(new WorkOrderActivityJpaEntity(activity.id(), activity.workOrderId(), activity.actorId(),
                activity.actorName(), activity.action(), activity.note(), activity.occurredAt()));
    }
    @Override
    public List<WorkOrderActivity> history(UUID workOrderId)
    {
        return repository.findByWorkOrderIdOrderByOccurredAtAsc(workOrderId).stream()
                .map(MaintenanceHistoryPersistenceAdapter::toDomain).toList();
    }
    @Override
    public List<WorkOrderActivity> recentActivities()
    {
        return repository.findTop10ByOrderByOccurredAtDesc().stream()
                .map(MaintenanceHistoryPersistenceAdapter::toDomain).toList();
    }
    private static WorkOrderActivity toDomain(WorkOrderActivityJpaEntity row)
    {
        return new WorkOrderActivity(row.getId(), row.getWorkOrderId(), row.getActorId(),
                row.getActorName(), row.getAction(), row.getNote(), row.getOccurredAt());
    }
}
