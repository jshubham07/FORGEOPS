package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.RecordAssetChangedUseCase;
import com.shubham.forgeops.maintenance.application.port.out.ProcessedEventPort;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.UUID;

@Service
public class RecordAssetChangedUseCaseImpl implements RecordAssetChangedUseCase
{
    private final ProcessedEventPort processedEvents;
    private final ReferenceRepositoryPort references;
    private final Clock clock;
    public RecordAssetChangedUseCaseImpl(ProcessedEventPort processedEvents, ReferenceRepositoryPort references, Clock clock)
    { this.processedEvents=processedEvents; this.references=references; this.clock=clock; }
    @Override @Transactional public void execute(UUID eventId, MachineReference reference)
    {
        if (processedEvents.contains(eventId)) return;
        references.saveMachine(reference);
        processedEvents.record(eventId, clock.instant());
    }
}
