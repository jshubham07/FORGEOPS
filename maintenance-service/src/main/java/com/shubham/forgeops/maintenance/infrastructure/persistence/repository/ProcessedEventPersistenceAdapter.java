package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.application.port.out.ProcessedEventPort;
import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.ProcessedEventJpaEntity;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.UUID;

@Component
public class ProcessedEventPersistenceAdapter implements ProcessedEventPort
{
    private final ProcessedEventJpaRepository repository;
    public ProcessedEventPersistenceAdapter(ProcessedEventJpaRepository repository)
    {
        this.repository = repository;
    }
    @Override
    public boolean contains(UUID eventId)
    {
        return repository.existsById(eventId);
    }
    @Override
    public void record(UUID eventId, Instant processedAt)
    {
        repository.saveAndFlush(new ProcessedEventJpaEntity(eventId, processedAt));
    }
}

