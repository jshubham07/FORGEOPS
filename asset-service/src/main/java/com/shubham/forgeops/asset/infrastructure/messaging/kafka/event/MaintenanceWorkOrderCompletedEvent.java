package com.shubham.forgeops.asset.infrastructure.messaging.kafka.event;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record MaintenanceWorkOrderCompletedEvent(UUID eventId, String eventType, int version,
                                                 Instant occurredAt, UUID aggregateId, String correlationId,
                                                 String machineId, LocalDate completedOn)
{
}
