package com.shubham.forgeops.auth.infrastructure.persistence.repository;

import com.shubham.forgeops.auth.infrastructure.persistence.entity.OutboxMessageJpaEntity;
import org.springframework.stereotype.Repository;

@Repository
public class OutboxPersistenceAdapter
{

    private final OutboxJpaRepository repository;

    public OutboxPersistenceAdapter(OutboxJpaRepository repository)
    {
        this.repository = repository;
    }

    public void save(OutboxMessageJpaEntity message)
    {
        repository.save(message);
    }

}
