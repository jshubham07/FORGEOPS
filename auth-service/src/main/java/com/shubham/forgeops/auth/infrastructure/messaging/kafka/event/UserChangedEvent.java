package com.shubham.forgeops.auth.infrastructure.messaging.kafka.event;

import java.time.Instant;
import java.util.UUID;

public record UserChangedEvent(
        UUID eventId,
        String eventType,
        int version,
        Instant occurredAt,
        UUID aggregateId,
        String correlationId,
        String email,
        String displayName,
        String role,
        boolean active
)
{

}
