package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.RecordUserChangedUseCase;
import com.shubham.forgeops.maintenance.application.port.out.ProcessedEventPort;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.TechnicianReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.UUID;

@Service
public class RecordUserChangedUseCaseImpl implements RecordUserChangedUseCase
{
    private final ProcessedEventPort processedEvents;
    private final ReferenceRepositoryPort references;
    private final Clock clock;
    public RecordUserChangedUseCaseImpl(ProcessedEventPort processedEvents, ReferenceRepositoryPort references, Clock clock)
    { this.processedEvents=processedEvents; this.references=references; this.clock=clock; }
    @Override @Transactional public void execute(UUID eventId, TechnicianReference reference)
    {
        if (processedEvents.contains(eventId)) return;
        references.saveTechnician(reference);
        processedEvents.record(eventId, clock.instant());
    }
}
