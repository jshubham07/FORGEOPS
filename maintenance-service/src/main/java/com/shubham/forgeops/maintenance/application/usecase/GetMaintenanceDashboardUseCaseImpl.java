package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.dto.DashboardSummary;
import com.shubham.forgeops.maintenance.application.port.in.GetMaintenanceDashboardUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.YearMonth;

@Service
public class GetMaintenanceDashboardUseCaseImpl implements GetMaintenanceDashboardUseCase
{
    private final MaintenanceRepositoryPort workOrders;
    private final Clock clock;
    private final MaintenanceHistoryPort history;

    public GetMaintenanceDashboardUseCaseImpl(MaintenanceRepositoryPort workOrders, MaintenanceHistoryPort history, Clock clock)
    {
        this.workOrders = workOrders;
        this.history = history;
        this.clock = clock;
    }

    @Override
    public DashboardSummary execute()
    {
        var counts = workOrders.countsByStatus();
        long open = counts.getOrDefault(WorkOrderStatus.CREATED, 0L) + counts.getOrDefault(WorkOrderStatus.ASSIGNED, 0L);
        long completed = counts.getOrDefault(WorkOrderStatus.COMPLETED, 0L);
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new DashboardSummary(total, open, counts.getOrDefault(WorkOrderStatus.IN_PROGRESS, 0L),
                counts.getOrDefault(WorkOrderStatus.SUBMITTED_FOR_REVIEW, 0L),
                completed,
                workOrders.countCompletedAfter(YearMonth.now(clock).atDay(1).atStartOfDay(clock.getZone()).toInstant()),
                workOrders.countUpcomingScheduledAfter(java.time.LocalDate.now(clock)), history.recentActivities(), counts);
    }
}
