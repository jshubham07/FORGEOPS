package com.shubham.forgeops.maintenance.application;

import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.application.usecase.GetTechnicianDashboardUseCaseImpl;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetTechnicianDashboardUseCaseTest
{
    @Test
    void dashboardUsesTechnicianScopedCountsAndRecentHistory()
    {
        var workOrders = mock(MaintenanceRepositoryPort.class);
        var technicianId = UUID.randomUUID();
        when(workOrders.countsByTechnician(technicianId)).thenReturn(Map.of(
                WorkOrderStatus.ASSIGNED, 2L,
                WorkOrderStatus.IN_PROGRESS, 1L,
                WorkOrderStatus.SUBMITTED_FOR_REVIEW, 3L,
                WorkOrderStatus.COMPLETED, 4L));
        when(workOrders.countForTechnician(technicianId)).thenReturn(12L);

        var result = new GetTechnicianDashboardUseCaseImpl(workOrders).execute(technicianId);

        assertEquals(12L, result.assigned());
        assertEquals(2L, result.pending());
        assertEquals(1L, result.inProgress());
        assertEquals(3L, result.submitted());
        assertEquals(4L, result.completedWorkOrders());
        verify(workOrders).recentCompletedForTechnician(technicianId, 5);
    }
}
