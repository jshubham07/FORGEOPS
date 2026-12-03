package com.shubham.forgeops.asset.infrastructure.messaging.kafka.consumer;

import com.shubham.forgeops.asset.application.port.in.ApplyMaintenanceCompletedUseCase;
import com.shubham.forgeops.asset.application.port.in.ApplyMaintenanceStartedUseCase;
import com.shubham.forgeops.asset.infrastructure.messaging.kafka.event.MaintenanceWorkOrderCompletedEvent;
import com.shubham.forgeops.asset.infrastructure.messaging.kafka.event.MaintenanceWorkOrderStartedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class MaintenanceEventConsumer
{
    private final ApplyMaintenanceStartedUseCase started;
    private final ApplyMaintenanceCompletedUseCase completed;
    private final JsonMapper jsonMapper;

    public MaintenanceEventConsumer(ApplyMaintenanceStartedUseCase started,
                                    ApplyMaintenanceCompletedUseCase completed, JsonMapper jsonMapper)
    {
        this.started = started;
        this.completed = completed;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "forgeops.maintenance-work-order-started.v1",
            groupId = "forgeops-asset-service-v1")
    public void onStarted(String payload)
    {
        try
        {
            var event = jsonMapper.readValue(payload, MaintenanceWorkOrderStartedEvent.class);
            started.execute(event.eventId(), event.machineId(), event.occurredAt());
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to process maintenance-started event.", exception);
        }
    }

    @KafkaListener(topics = "forgeops.maintenance-work-order-completed.v1",
            groupId = "forgeops-asset-service-v1")
    public void onCompleted(String payload)
    {
        try
        {
            var event = jsonMapper.readValue(payload, MaintenanceWorkOrderCompletedEvent.class);
            completed.execute(event.eventId(), event.machineId(), event.completedOn(), event.occurredAt());
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to process maintenance-completed event.", exception);
        }
    }
}
