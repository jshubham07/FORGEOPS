package com.shubham.forgeops.asset.application.port.in;

import java.util.UUID;
import java.time.Instant;

public interface ApplyMaintenanceStartedUseCase
{
    void execute(UUID eventId, String machineId, Instant occurredAt);
}
