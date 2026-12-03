package com.shubham.forgeops.asset.infrastructure.persistence.repository;

import com.shubham.forgeops.asset.infrastructure.persistence.entity.OutboxMessageJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxJpaRepository extends JpaRepository<OutboxMessageJpaEntity, UUID>
{
    @Query("select e from OutboxMessageJpaEntity e where e.publishedAt is null and e.nextAttemptAt <= :now order by e.createdAt")
    List<OutboxMessageJpaEntity> findDue(Instant now, org.springframework.data.domain.Pageable pageable);
}
