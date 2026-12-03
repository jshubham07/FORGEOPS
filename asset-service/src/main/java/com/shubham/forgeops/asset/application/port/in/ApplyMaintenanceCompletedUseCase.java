package com.shubham.forgeops.asset.application.port.in;

import java.time.LocalDate;
import java.util.UUID;

public interface ApplyMaintenanceCompletedUseCase
{
    void execute(UUID eventId, String machineId, LocalDate completedOn, java.time.Instant occurredAt);
}
