package com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.consumer;

import com.shubham.forgeops.maintenance.application.port.in.RecordAssetChangedUseCase;
import com.shubham.forgeops.maintenance.application.port.in.RecordUserChangedUseCase;
import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import com.shubham.forgeops.maintenance.domain.model.TechnicianReference;
import com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.event.AssetChangedEvent;
import com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.event.UserChangedEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class ReferenceEventConsumer
{
    private final RecordUserChangedUseCase users;
    private final RecordAssetChangedUseCase assets;
    private final JsonMapper jsonMapper;
    public ReferenceEventConsumer(RecordUserChangedUseCase users, RecordAssetChangedUseCase assets, JsonMapper jsonMapper)
    {
        this.users = users;
        this.assets = assets;
        this.jsonMapper = jsonMapper;
    }
    @KafkaListener(topics = "forgeops.user-changed.v1", groupId = "forgeops-maintenance-service-v1")
    public void onUserChanged(String payload)
    {
        try
        {
            var event = jsonMapper.readValue(payload, UserChangedEvent.class);
            if (!"UserChanged".equals(event.eventType()) || event.version() != 1) throw new IllegalArgumentException("Unsupported user event version.");
            users.execute(event.eventId(), new TechnicianReference(event.aggregateId(), event.email(), event.displayName(), event.role(), event.active()));
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to consume user-changed event.", exception);
        }
    }
    @KafkaListener(topics = "forgeops.asset-changed.v1", groupId = "forgeops-maintenance-service-v1")
    public void onAssetChanged(String payload)
    {
        try
        {
            var event = jsonMapper.readValue(payload, AssetChangedEvent.class);
            if (!"AssetChanged".equals(event.eventType()) || event.version() != 1) throw new IllegalArgumentException("Unsupported asset event version.");
            assets.execute(event.eventId(), new MachineReference(event.aggregateId(), event.machineId(), event.name(), event.department(), event.factoryLocation(), event.status()));
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to consume asset-changed event.", exception);
        }
    }
}
