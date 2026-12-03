package com.shubham.forgeops.maintenance.infrastructure.persistence.entity;

import com.shubham.forgeops.maintenance.domain.model.MaintenanceType;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderPriority;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Entity
@Table(name = "maintenance_work_orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkOrderJpaEntity
{
    @Id private UUID id;
    @Column(name = "work_order_number", nullable = false, unique = true, length = 20) private String workOrderId;
    @Column(name = "asset_id", nullable = false) private UUID assetId;
    @Column(name = "machine_id", nullable = false, length = 16) private String machineId;
    @Column(name = "machine_name", nullable = false, length = 160) private String machineName;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24) private MaintenanceType type;
    @Column(nullable = false, length = 3000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24) private WorkOrderPriority priority;
    @Column(name = "technician_id") private UUID technicianId;
    @Column(name = "technician_name", length = 180) private String technicianName;
    @Column(name = "scheduled_date") private LocalDate scheduledDate;
    @Column(name = "started_at") private Instant startedAt;
    @Column(name = "completed_at") private Instant completedAt;
    @Column(name = "work_performed", columnDefinition = "text") private String workPerformed;
    @Column(name = "spare_parts_used", columnDefinition = "text") private String sparePartsUsed;
    @Column(name = "labour_hours", precision = 9, scale = 2) private BigDecimal labourHours;
    @Column(name = "maintenance_cost", precision = 14, scale = 2) private BigDecimal maintenanceCost;
    @Column(name = "technician_notes", columnDefinition = "text") private String technicianNotes;
    @Column(name = "manager_review_notes", columnDefinition = "text") private String managerReviewNotes;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32) private WorkOrderStatus status;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    public WorkOrderJpaEntity(UUID id, String workOrderId, UUID assetId, String machineId, String machineName,
                              MaintenanceType type, String description, WorkOrderPriority priority, UUID technicianId,
                              String technicianName, LocalDate scheduledDate, Instant startedAt, Instant completedAt,
                              String workPerformed, String sparePartsUsed, BigDecimal labourHours,
                              BigDecimal maintenanceCost, String technicianNotes, String managerReviewNotes,
                              WorkOrderStatus status, Instant createdAt, Instant updatedAt)
    {
        this.id=id; this.workOrderId=workOrderId; this.assetId=assetId; this.machineId=machineId; this.machineName=machineName;
        this.type=type; this.description=description; this.priority=priority; this.technicianId=technicianId;
        this.technicianName=technicianName; this.scheduledDate=scheduledDate; this.startedAt=startedAt;
        this.completedAt=completedAt; this.workPerformed=workPerformed; this.sparePartsUsed=sparePartsUsed;
        this.labourHours=labourHours; this.maintenanceCost=maintenanceCost; this.technicianNotes=technicianNotes;
        this.managerReviewNotes=managerReviewNotes; this.status=status; this.createdAt=createdAt; this.updatedAt=updatedAt;
    }
}
