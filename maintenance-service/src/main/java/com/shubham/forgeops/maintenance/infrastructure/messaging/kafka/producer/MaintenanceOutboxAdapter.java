package com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.producer;

import com.shubham.forgeops.maintenance.application.port.out.MaintenanceOutboxPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.event.MaintenanceWorkOrderCompletedEvent;
import com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.event.MaintenanceWorkOrderStartedEvent;
import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.OutboxMessageJpaEntity;
import com.shubham.forgeops.maintenance.infrastructure.persistence.repository.OutboxJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;
import java.time.Clock;
import java.util.UUID;

@Component
public class MaintenanceOutboxAdapter implements MaintenanceOutboxPort
{
    public static final String STARTED_TOPIC = "forgeops.maintenance-work-order-started.v1";
    public static final String COMPLETED_TOPIC = "forgeops.maintenance-work-order-completed.v1";
    private final OutboxJpaRepository outbox;
    private final JsonMapper jsonMapper;
    private final Clock clock;
    public MaintenanceOutboxAdapter(OutboxJpaRepository outbox, JsonMapper jsonMapper, Clock clock)
    {
        this.outbox = outbox;
        this.jsonMapper = jsonMapper;
        this.clock = clock;
    }
    @Override
    @Transactional
    public void enqueueStarted(WorkOrder workOrder, String correlationId)
    {
        var eventId = UUID.randomUUID();
        var event = new MaintenanceWorkOrderStartedEvent(eventId, "MaintenanceWorkOrderStarted", 1, clock.instant(),
                workOrder.id(), correlationId, workOrder.workOrderId(), workOrder.machineId());
        enqueue(eventId, STARTED_TOPIC, event.eventType(), workOrder.id(), correlationId, event);
    }
    @Override
    @Transactional
    public void enqueueCompleted(WorkOrder workOrder, String correlationId)
    {
        var eventId = UUID.randomUUID();
        var event = new MaintenanceWorkOrderCompletedEvent(eventId, "MaintenanceWorkOrderCompleted", 1, clock.instant(),
                workOrder.id(), correlationId, workOrder.workOrderId(), workOrder.machineId(),
                workOrder.completedAt().atZone(clock.getZone()).toLocalDate());
        enqueue(eventId, COMPLETED_TOPIC, event.eventType(), workOrder.id(), correlationId, event);
    }
    private void enqueue(UUID eventId, String topic, String type, UUID aggregateId, String correlationId, Object event)
    {
        try
        {
            outbox.save(new OutboxMessageJpaEntity(eventId, topic, type, 1, aggregateId, correlationId,
                    jsonMapper.writeValueAsString(event), clock.instant()));
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to serialize a maintenance event.", exception);
        }
    }
}
