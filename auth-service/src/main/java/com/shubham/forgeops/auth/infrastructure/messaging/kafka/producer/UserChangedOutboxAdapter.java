package com.shubham.forgeops.auth.infrastructure.messaging.kafka.producer;

import com.shubham.forgeops.auth.application.port.out.UserChangedOutboxPort;
import com.shubham.forgeops.auth.domain.model.Account;
import com.shubham.forgeops.auth.infrastructure.messaging.kafka.event.UserChangedEvent;
import com.shubham.forgeops.auth.infrastructure.persistence.entity.OutboxMessageJpaEntity;
import com.shubham.forgeops.auth.infrastructure.persistence.repository.OutboxPersistenceAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

@Component
public class UserChangedOutboxAdapter implements UserChangedOutboxPort
{

    public static final String TOPIC = "forgeops.user-changed.v1";

    private final OutboxPersistenceAdapter outboxPersistence;
    private final JsonMapper jsonMapper;

    public UserChangedOutboxAdapter(OutboxPersistenceAdapter outboxPersistence, JsonMapper jsonMapper)
    {
        this.outboxPersistence = outboxPersistence;
        this.jsonMapper = jsonMapper;
    }

    @Override
    @Transactional
    public void enqueue(Account account, String correlationId)
    {
        UUID eventId = UUID.randomUUID();
        Instant occurredAt = Instant.now();
        UserChangedEvent event = new UserChangedEvent(
                eventId,
                "UserChanged",
                1,
                occurredAt,
                account.id(),
                correlationId,
                account.email(),
                account.displayName(),
                account.role().name(),
                account.active()
        );

        try
        {
            String payload = jsonMapper.writeValueAsString(event);
            outboxPersistence.save(new OutboxMessageJpaEntity(
                    eventId,
                    TOPIC,
                    event.eventType(),
                    event.version(),
                    account.id(),
                    correlationId,
                    payload,
                    occurredAt
            ));
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to serialize the UserChanged event.", exception);
        }
    }

}
