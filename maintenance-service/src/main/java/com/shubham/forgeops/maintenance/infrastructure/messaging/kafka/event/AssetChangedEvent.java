package com.shubham.forgeops.maintenance.infrastructure.messaging.kafka.event;

import java.time.Instant;
import java.util.UUID;

public record AssetChangedEvent(UUID eventId, String eventType, int version, Instant occurredAt,
                                UUID aggregateId, String correlationId, String machineId, String name,
                                String department, String factoryLocation, String status)
{
}
