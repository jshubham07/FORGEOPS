package com.shubham.forgeops.maintenance.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.util.UUID;

@Getter @Entity @Table(name = "technician_references") @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TechnicianReferenceJpaEntity
{
    @Id private UUID id;
    @Convert(converter = com.shubham.forgeops.maintenance.infrastructure.persistence.converter.AesGcmStringConverter.class)
    @Column(nullable = false, length = 512) private String email;
    @Column(name = "display_name", nullable = false, length = 180) private String displayName;
    @Column(nullable = false, length = 40) private String role;
    @Column(nullable = false) private boolean active;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    public TechnicianReferenceJpaEntity(UUID id, String email, String displayName, String role, boolean active, Instant updatedAt)
    {
        this.id=id; this.email=email; this.displayName=displayName; this.role=role; this.active=active; this.updatedAt=updatedAt;
    }
}
