package com.shubham.forgeops.maintenance.application;

import com.shubham.forgeops.maintenance.application.port.out.MaintenanceHistoryPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.application.usecase.GetMaintenanceDashboardUseCaseImpl;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetMaintenanceDashboardUseCaseTest
{
    @Test
    void dashboardCombinesPersistedStatusAndDateCounts()
    {
        var workOrders = mock(MaintenanceRepositoryPort.class);
        var history = mock(MaintenanceHistoryPort.class);
        var clock = Clock.fixed(Instant.parse("2026-11-28T06:30:00Z"), ZoneId.of("Asia/Kolkata"));
        when(history.recentActivities()).thenReturn(List.of());
        when(workOrders.countsByStatus()).thenReturn(Map.of(
                WorkOrderStatus.CREATED, 2L,
                WorkOrderStatus.ASSIGNED, 3L,
                WorkOrderStatus.IN_PROGRESS, 4L,
                WorkOrderStatus.SUBMITTED_FOR_REVIEW, 1L,
                WorkOrderStatus.COMPLETED, 5L,
                WorkOrderStatus.CANCELLED, 1L));
        when(workOrders.countCompletedAfter(any(Instant.class))).thenReturn(2L);
        when(workOrders.countUpcomingScheduledAfter(any(LocalDate.class))).thenReturn(7L);

        var result = new GetMaintenanceDashboardUseCaseImpl(workOrders, history, clock).execute();

        assertEquals(16L, result.totalWorkOrders());
        assertEquals(5L, result.open());
        assertEquals(4L, result.inProgress());
        assertEquals(1L, result.awaitingReview());
        assertEquals(5L, result.completedWorkOrders());
        assertEquals(2L, result.completedThisMonth());
        assertEquals(7L, result.upcomingScheduledMaintenance());
        verify(workOrders).countCompletedAfter(Instant.parse("2026-10-31T18:30:00Z"));
        verify(workOrders).countUpcomingScheduledAfter(LocalDate.of(2026, 11, 28));
    }
}
