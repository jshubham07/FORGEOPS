package com.shubham.forgeops.auth.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_messages")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboxMessageJpaEntity
{

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(nullable = false, length = 160)
    private String topic;

    @Column(name = "event_type", nullable = false, length = 100)
    private String eventType;

    @Column(name = "event_version", nullable = false)
    private int eventVersion;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "correlation_id", length = 100)
    private String correlationId;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    public OutboxMessageJpaEntity(
            UUID eventId,
            String topic,
            String eventType,
            int eventVersion,
            UUID aggregateId,
            String correlationId,
            String payload,
            Instant occurredAt
    )
    {
        this.eventId = eventId;
        this.topic = topic;
        this.eventType = eventType;
        this.eventVersion = eventVersion;
        this.aggregateId = aggregateId;
        this.correlationId = correlationId;
        this.payload = payload;
        this.occurredAt = occurredAt;
        this.createdAt = Instant.now();
        this.nextAttemptAt = occurredAt;
    }

    public void markPublished(Instant now)
    {
        this.publishedAt = now;
        this.lastError = null;
    }

    public void markFailed(Instant now, String errorMessage)
    {
        this.attempts++;
        long delaySeconds = Math.min(300, 1L << Math.min(this.attempts, 8));
        this.nextAttemptAt = now.plusSeconds(delaySeconds);
        this.lastError = errorMessage.length() > 500 ? errorMessage.substring(0, 500) : errorMessage;
    }

}
