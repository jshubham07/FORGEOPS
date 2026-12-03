package com.shubham.forgeops.maintenance.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Getter @Entity @Table(name = "work_order_history") @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkOrderActivityJpaEntity
{
    @Id private UUID id;
    @Column(name = "work_order_id", nullable = false) private UUID workOrderId;
    @Column(name = "actor_id", nullable = false) private UUID actorId;
    @Column(name = "actor_name", nullable = false, length = 180) private String actorName;
    @Column(nullable = false, length = 40) private String action;
    @Column(columnDefinition = "text") private String note;
    @Column(name = "occurred_at", nullable = false) private Instant occurredAt;
    public WorkOrderActivityJpaEntity(UUID id, UUID workOrderId, UUID actorId, String actorName,
                                      String action, String note, Instant occurredAt)
    {
        this.id=id; this.workOrderId=workOrderId; this.actorId=actorId; this.actorName=actorName;
        this.action=action; this.note=note; this.occurredAt=occurredAt;
    }
}
