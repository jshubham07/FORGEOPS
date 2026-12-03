package com.shubham.forgeops.asset.infrastructure.messaging.kafka.producer;

import com.shubham.forgeops.asset.application.port.out.AssetChangedOutboxPort;
import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.infrastructure.messaging.kafka.event.AssetChangedEvent;
import com.shubham.forgeops.asset.infrastructure.persistence.entity.OutboxMessageJpaEntity;
import com.shubham.forgeops.asset.infrastructure.persistence.repository.OutboxJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.util.UUID;

@Component
public class AssetChangedOutboxAdapter implements AssetChangedOutboxPort
{
    public static final String TOPIC = "forgeops.asset-changed.v1";

    private final OutboxJpaRepository outbox;
    private final JsonMapper jsonMapper;
    private final Clock clock;

    public AssetChangedOutboxAdapter(OutboxJpaRepository outbox, JsonMapper jsonMapper, Clock clock)
    {
        this.outbox = outbox;
        this.jsonMapper = jsonMapper;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void enqueue(Asset asset, String correlationId)
    {
        UUID eventId = UUID.randomUUID();
        var event = new AssetChangedEvent(eventId, "AssetChanged", 1, clock.instant(), asset.id(), correlationId,
                asset.machineId(), asset.name(), asset.department(), asset.factoryLocation(), asset.status().name());
        try
        {
            outbox.save(new OutboxMessageJpaEntity(eventId, TOPIC, event.eventType(), event.version(),
                    asset.id(), correlationId, jsonMapper.writeValueAsString(event), event.occurredAt()));
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to serialize the AssetChanged event.", exception);
        }
    }
}
