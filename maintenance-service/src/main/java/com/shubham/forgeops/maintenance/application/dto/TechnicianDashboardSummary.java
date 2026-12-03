package com.shubham.forgeops.maintenance.application.dto;

import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import java.util.List;

public record TechnicianDashboardSummary(long assigned, long pending, long inProgress, long submitted,
                                         long completedWorkOrders, List<WorkOrder> recentCompleted)
{
}
