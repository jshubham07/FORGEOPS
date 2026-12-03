package com.shubham.forgeops.maintenance.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record WorkOrder(UUID id, String workOrderId, UUID assetId, String machineId, String machineName,
                        MaintenanceType type, String description, WorkOrderPriority priority, UUID technicianId,
                        String technicianName, LocalDate scheduledDate, Instant startedAt, Instant completedAt,
                        String workPerformed, String sparePartsUsed, BigDecimal labourHours,
                        BigDecimal maintenanceCost, String technicianNotes, String managerReviewNotes,
                        WorkOrderStatus status, Instant createdAt, Instant updatedAt)
{
    public WorkOrder updateDetails(MaintenanceType nextType, String nextDescription, WorkOrderPriority nextPriority,
                                   LocalDate nextScheduledDate, Instant now)
    {
        if (status != WorkOrderStatus.CREATED && status != WorkOrderStatus.ASSIGNED)
            throw new IllegalStateException("Work order details can only be changed before work starts.");
        if (nextType == null || nextPriority == null)
            throw new IllegalArgumentException("Maintenance type and priority are required.");
        if (nextDescription == null || nextDescription.isBlank())
            throw new IllegalArgumentException("Work description is required.");
        return new WorkOrder(id, workOrderId, assetId, machineId, machineName, nextType, nextDescription.trim(),
                nextPriority, technicianId, technicianName, nextScheduledDate, startedAt, completedAt, workPerformed,
                sparePartsUsed, labourHours, maintenanceCost, technicianNotes, managerReviewNotes, status,
                createdAt, now);
    }

    public WorkOrder assign(UUID userId, String displayName, Instant now)
    {
        requireStatus(WorkOrderStatus.CREATED, "Only a new work order can be assigned.");
        return copy(userId, displayName, scheduledDate, startedAt, completedAt, workPerformed, sparePartsUsed,
                labourHours, maintenanceCost, technicianNotes, managerReviewNotes, WorkOrderStatus.ASSIGNED, now);
    }

    public WorkOrder start(UUID userId, Instant now)
    {
        requireTechnician(userId);
        requireStatus(WorkOrderStatus.ASSIGNED, "Only an assigned work order can be started.");
        return copy(technicianId, technicianName, scheduledDate, now, completedAt, workPerformed, sparePartsUsed,
                labourHours, maintenanceCost, technicianNotes, managerReviewNotes, WorkOrderStatus.IN_PROGRESS, now);
    }

    public WorkOrder submit(UUID userId, String performed, String parts, BigDecimal hours, BigDecimal cost,
                            String notes, Instant now)
    {
        requireTechnician(userId);
        requireStatus(WorkOrderStatus.IN_PROGRESS, "Only in-progress work can be submitted for review.");
        if (performed == null || performed.isBlank()) throw new IllegalArgumentException("Work performed is required.");
        return copy(technicianId, technicianName, scheduledDate, startedAt, completedAt, performed.trim(),
                clean(parts), hours, cost, clean(notes), managerReviewNotes, WorkOrderStatus.SUBMITTED_FOR_REVIEW, now);
    }

    public WorkOrder approve(String reviewNotes, Instant now)
    {
        requireStatus(WorkOrderStatus.SUBMITTED_FOR_REVIEW, "Only submitted work can be approved.");
        return copy(technicianId, technicianName, scheduledDate, startedAt, now, workPerformed, sparePartsUsed,
                labourHours, maintenanceCost, technicianNotes, clean(reviewNotes), WorkOrderStatus.COMPLETED, now);
    }

    public WorkOrder returnForRework(String reviewNotes, Instant now)
    {
        requireStatus(WorkOrderStatus.SUBMITTED_FOR_REVIEW, "Only submitted work can be returned.");
        if (reviewNotes == null || reviewNotes.isBlank()) throw new IllegalArgumentException("A rework explanation is required.");
        return copy(technicianId, technicianName, scheduledDate, startedAt, completedAt, workPerformed, sparePartsUsed,
                labourHours, maintenanceCost, technicianNotes, reviewNotes.trim(), WorkOrderStatus.IN_PROGRESS, now);
    }

    public WorkOrder cancel(Instant now)
    {
        if (status != WorkOrderStatus.CREATED && status != WorkOrderStatus.ASSIGNED)
            throw new IllegalStateException("Work can only be cancelled before a technician starts it.");
        return copy(technicianId, technicianName, scheduledDate, startedAt, completedAt, workPerformed, sparePartsUsed,
                labourHours, maintenanceCost, technicianNotes, managerReviewNotes, WorkOrderStatus.CANCELLED, now);
    }

    private void requireTechnician(UUID userId)
    {
        if (technicianId == null || !technicianId.equals(userId))
            throw new IllegalStateException("Only the assigned technician can perform this action.");
    }

    private void requireStatus(WorkOrderStatus required, String message)
    {
        if (status != required) throw new IllegalStateException(message);
    }

    private WorkOrder copy(UUID assignedId, String assignedName, LocalDate schedule, Instant start, Instant complete,
                           String performed, String parts, BigDecimal hours, BigDecimal cost, String techNotes,
                           String reviewNotes, WorkOrderStatus nextStatus, Instant now)
    {
        return new WorkOrder(id, workOrderId, assetId, machineId, machineName, type, description, priority,
                assignedId, assignedName, schedule, start, complete, performed, parts, hours, cost, techNotes,
                reviewNotes, nextStatus, createdAt, now);
    }

    private static String clean(String value)
    {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
