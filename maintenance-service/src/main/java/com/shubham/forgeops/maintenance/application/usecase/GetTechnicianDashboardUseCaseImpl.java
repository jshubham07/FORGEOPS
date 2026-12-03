package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.dto.TechnicianDashboardSummary;
import com.shubham.forgeops.maintenance.application.port.in.GetTechnicianDashboardUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class GetTechnicianDashboardUseCaseImpl implements GetTechnicianDashboardUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    public GetTechnicianDashboardUseCaseImpl(MaintenanceRepositoryPort workOrders)
    {
        this.workOrders = workOrders;
    }
    @Override
    public TechnicianDashboardSummary execute(UUID technicianId)
    {
        var counts = workOrders.countsByTechnician(technicianId);
        long pending = counts.getOrDefault(WorkOrderStatus.ASSIGNED, 0L);
        long inProgress = counts.getOrDefault(WorkOrderStatus.IN_PROGRESS, 0L);
        long submitted = counts.getOrDefault(WorkOrderStatus.SUBMITTED_FOR_REVIEW, 0L);
        long completed = counts.getOrDefault(WorkOrderStatus.COMPLETED, 0L);
        long assigned = workOrders.countForTechnician(technicianId);
        return new TechnicianDashboardSummary(assigned, pending, inProgress, submitted, completed,
                workOrders.recentCompletedForTechnician(technicianId, 5));
    }
}
