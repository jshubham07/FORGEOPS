package com.shubham.forgeops.maintenance.application.port.out;

import com.shubham.forgeops.maintenance.application.dto.WorkOrderSearch;
import com.shubham.forgeops.maintenance.application.dto.PageSpec;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface MaintenanceRepositoryPort
{
    long nextWorkOrderNumber();
    WorkOrder save(WorkOrder workOrder);
    Optional<WorkOrder> findById(UUID id);
    PageResult<WorkOrder> search(WorkOrderSearch search);
    PageResult<WorkOrder> completedForAsset(UUID assetId, PageSpec page);
    Map<WorkOrderStatus, Long> countsByStatus();
    long countCompletedAfter(Instant since);
    long countUpcomingScheduledAfter(LocalDate from);
    long countForTechnician(UUID technicianId);
    Map<WorkOrderStatus, Long> countsByTechnician(UUID technicianId);
    java.util.List<WorkOrder> recentCompletedForTechnician(UUID technicianId, int limit);
    java.util.List<WorkOrder> overdueBefore(LocalDate dateExclusive, UUID technicianId, int limit);
    long countOverdueBefore(LocalDate dateExclusive, UUID technicianId);
}
