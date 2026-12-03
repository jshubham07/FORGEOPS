package com.shubham.forgeops.maintenance.domain.model;

import java.time.Instant;
import java.util.UUID;

public record WorkOrderActivity(UUID id, UUID workOrderId, UUID actorId, String actorName,
                                String action, String note, Instant occurredAt)
{
}
