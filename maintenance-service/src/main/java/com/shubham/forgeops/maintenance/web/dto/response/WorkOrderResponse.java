package com.shubham.forgeops.maintenance.web.dto.response;
import com.shubham.forgeops.maintenance.domain.model.MaintenanceType;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderPriority;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
public record WorkOrderResponse(UUID id, String workOrderId, UUID assetId, String machineId, String machineName,
                               MaintenanceType type, String description, WorkOrderPriority priority,
                               UUID technicianId, String technicianName, LocalDate scheduledDate, Instant startedAt,
                               Instant completedAt, String workPerformed, String sparePartsUsed, BigDecimal labourHours,
                               BigDecimal maintenanceCost, String technicianNotes, String managerReviewNotes,
                               WorkOrderStatus status, Instant createdAt, Instant updatedAt)
{
    public static WorkOrderResponse from(WorkOrder workOrder)
    {
        return new WorkOrderResponse(workOrder.id(), workOrder.workOrderId(), workOrder.assetId(), workOrder.machineId(),
                workOrder.machineName(), workOrder.type(), workOrder.description(), workOrder.priority(),
                workOrder.technicianId(), workOrder.technicianName(), workOrder.scheduledDate(), workOrder.startedAt(),
                workOrder.completedAt(), workOrder.workPerformed(), workOrder.sparePartsUsed(), workOrder.labourHours(),
                workOrder.maintenanceCost(), workOrder.technicianNotes(), workOrder.managerReviewNotes(),
                workOrder.status(), workOrder.createdAt(), workOrder.updatedAt());
    }
}
