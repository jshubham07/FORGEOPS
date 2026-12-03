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
@Table(name = "outbox_messages")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboxMessageJpaEntity
{
    @Id
    private UUID eventId;
    @Column(nullable = false, length = 200)
    private String topic;
    @Column(nullable = false, length = 100)
    private String eventType;
    @Column(nullable = false)
    private int version;
    @Column(nullable = false)
    private UUID aggregateId;
    private String correlationId;
    @Column(nullable = false, columnDefinition = "text")
    private String payload;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant nextAttemptAt;
    @Column(nullable = false)
    private int attempts;
    private Instant publishedAt;
    @Column(length = 500)
    private String lastError;

    public OutboxMessageJpaEntity(UUID eventId, String topic, String eventType, int version, UUID aggregateId,
                                  String correlationId, String payload, Instant createdAt)
    {
        this.eventId = eventId;
        this.topic = topic;
        this.eventType = eventType;
        this.version = version;
        this.aggregateId = aggregateId;
        this.correlationId = correlationId;
        this.payload = payload;
        this.createdAt = createdAt;
        this.nextAttemptAt = createdAt;
    }

    public void markPublished(Instant now)
    {
        publishedAt = now;
        lastError = null;
    }

    public void recordFailure(Instant now, String error)
    {
        attempts++;
        long delaySeconds = Math.min(300, 1L << Math.min(attempts, 8));
        nextAttemptAt = now.plusSeconds(delaySeconds);
        lastError = error.length() > 500 ? error.substring(0, 500) : error;
    }
}
