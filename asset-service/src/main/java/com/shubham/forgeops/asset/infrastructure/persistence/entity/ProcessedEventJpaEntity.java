package com.shubham.forgeops.asset.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "processed_event_ids")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessedEventJpaEntity
{
    @Id
    private UUID eventId;
    @Column(nullable = false)
    private Instant processedAt;

    public ProcessedEventJpaEntity(UUID eventId, Instant processedAt)
    {
        this.eventId = eventId;
        this.processedAt = processedAt;
    }
}
