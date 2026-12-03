package com.shubham.forgeops.asset.application.usecase;

import com.shubham.forgeops.asset.application.port.in.ApplyMaintenanceCompletedUseCase;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.application.port.out.ProcessedEventPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

@Service
public class ApplyMaintenanceCompletedUseCaseImpl implements ApplyMaintenanceCompletedUseCase
{
    private final AssetRepositoryPort assets;
    private final ProcessedEventPort processedEvents;
    private final Clock clock;

    public ApplyMaintenanceCompletedUseCaseImpl(AssetRepositoryPort assets, ProcessedEventPort processedEvents, Clock clock)
    {
        this.assets = assets;
        this.processedEvents = processedEvents;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void execute(UUID eventId, String machineId, LocalDate completedOn, Instant occurredAt)
    {
        if (processedEvents.contains(eventId)) return;
        var asset = assets.findByMachineId(machineId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown machine ID in maintenance event."));
        assets.save(asset.maintenanceCompleted(completedOn, occurredAt, clock.instant()));
        processedEvents.record(eventId, clock.instant());
    }
}
