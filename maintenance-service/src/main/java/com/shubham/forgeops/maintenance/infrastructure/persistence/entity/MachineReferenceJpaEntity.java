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

@Getter @Entity @Table(name = "machine_references") @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MachineReferenceJpaEntity
{
    @Id private UUID id;
    @Column(name = "machine_id", nullable = false, length = 16) private String machineId;
    @Column(nullable = false, length = 160) private String name;
    @Column(nullable = false, length = 120) private String department;
    @Column(name = "factory_location", nullable = false, length = 180) private String factoryLocation;
    @Column(nullable = false, length = 32) private String status;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    public MachineReferenceJpaEntity(UUID id, String machineId, String name, String department,
                                     String factoryLocation, String status, Instant updatedAt)
    {
        this.id=id; this.machineId=machineId; this.name=name; this.department=department;
        this.factoryLocation=factoryLocation; this.status=status; this.updatedAt=updatedAt;
    }
}
