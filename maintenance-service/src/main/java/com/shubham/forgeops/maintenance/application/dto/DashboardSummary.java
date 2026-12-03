package com.shubham.forgeops.maintenance.application.dto;

import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import java.util.List;
import java.util.Map;

public record DashboardSummary(long totalWorkOrders, long open, long inProgress, long awaitingReview,
                               long completedWorkOrders, long completedThisMonth,
                               long upcomingScheduledMaintenance, List<WorkOrderActivity> recentActivities,
                               Map<WorkOrderStatus, Long> byStatus)
{
}
