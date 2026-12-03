package com.shubham.forgeops.maintenance.infrastructure.ai;

import com.shubham.forgeops.maintenance.application.dto.ChatRole;
import com.shubham.forgeops.maintenance.application.dto.ChatTurn;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import com.shubham.forgeops.maintenance.application.dto.WorkOrderSearch;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import com.shubham.forgeops.maintenance.domain.model.MaintenanceType;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderPriority;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

class ForgeOpsChatContextAdapterTest
{
    @Test
    void limitsTechnicianContextToTheirOwnAssignedOrders()
    {
        UUID technicianId = UUID.randomUUID();
        UUID assetId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-01T10:00:00Z");
        var order = new WorkOrder(UUID.randomUUID(), "WO-00007", assetId, "MCH-000007", "Press 7",
                MaintenanceType.PREVENTIVE, "Inspect the main bearing", WorkOrderPriority.HIGH,
                technicianId, "Hidden Technician Name", LocalDate.of(2026, 12, 2), null, null,
                null, null, null, null, null, null, WorkOrderStatus.ASSIGNED, now, now);
        var machine = new MachineReference(assetId, "MCH-000007", "Press 7", "Fabrication", "Plant 2", "OPERATIONAL");
        MaintenanceRepositoryPort workOrders = mock(MaintenanceRepositoryPort.class);
        ReferenceRepositoryPort references = mock(ReferenceRepositoryPort.class);
        when(workOrders.countsByTechnician(technicianId)).thenReturn(Map.of(WorkOrderStatus.ASSIGNED, 1L));
        when(workOrders.countForTechnician(technicianId)).thenReturn(1L);
        when(workOrders.search(any(WorkOrderSearch.class)))
                .thenReturn(new PageResult<>(List.of(order), 0, 24, 1, 1, true, true));
        when(references.findMachine(assetId)).thenReturn(Optional.of(machine));
        var contextAdapter = new ForgeOpsChatContextAdapter(workOrders, references,
                Clock.fixed(now, ZoneOffset.UTC));

        String context = contextAdapter.retrieve("Show my assigned tasks", technicianId, ChatRole.TECHNICIAN, List.of());

        verify(workOrders).search(argThat(search -> technicianId.equals(search.technicianId())
                && search.status() == WorkOrderStatus.ASSIGNED));
        assertTrue(context.contains("WO-00007"));
        assertTrue(context.contains("Press 7"));
        assertFalse(context.contains("Hidden Technician Name"));
    }

    @Test
    void givesAdministratorsSummariesWithoutIndividualWorkOrderRecords()
    {
        UUID adminId = UUID.randomUUID();
        MaintenanceRepositoryPort workOrders = mock(MaintenanceRepositoryPort.class);
        ReferenceRepositoryPort references = mock(ReferenceRepositoryPort.class);
        when(workOrders.countsByStatus()).thenReturn(Map.of(WorkOrderStatus.ASSIGNED, 2L));
        when(references.listMachines()).thenReturn(List.of(new MachineReference(UUID.randomUUID(),
                "MCH-000001", "Hydraulic Press", "Fabrication", "Plant 1", "OPERATIONAL")));
        var contextAdapter = new ForgeOpsChatContextAdapter(workOrders, references,
                Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC));

        String context = contextAdapter.retrieve("Summarize maintenance workload", adminId, ChatRole.ADMIN, List.of());

        assertTrue(context.contains("2 total"));
        assertTrue(context.contains("ASSIGNED=2"));
        assertTrue(context.contains("Individual work-order records are not included"));
        assertFalse(context.contains("WO-"));
        verify(workOrders, never()).search(any(WorkOrderSearch.class));
    }

    @Test
    void doesNotReadBusinessRecordsForGeneralWorkflowGuidance()
    {
        MaintenanceRepositoryPort workOrders = mock(MaintenanceRepositoryPort.class);
        ReferenceRepositoryPort references = mock(ReferenceRepositoryPort.class);
        var contextAdapter = new ForgeOpsChatContextAdapter(workOrders, references,
                Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC));

        String context = contextAdapter.retrieve("How do I create a maintenance request?", UUID.randomUUID(),
                ChatRole.MAINTENANCE_MANAGER, List.of());

        assertTrue(context.contains("No live business records were retrieved"));
        verifyNoInteractions(workOrders, references);
    }

    @Test
    void usesBoundedMachineDetailsAndAccurateStatusTotalsForAssetQuestions()
    {
        UUID managerId = UUID.randomUUID();
        ReferenceRepositoryPort references = mock(ReferenceRepositoryPort.class);
        MaintenanceRepositoryPort workOrders = mock(MaintenanceRepositoryPort.class);
        when(references.countMachineStatuses()).thenReturn(Map.of("OPERATIONAL", 8L,
                "UNDER_MAINTENANCE", 2L, "INACTIVE", 1L));
        when(references.listMachinesForAssistant(30, true)).thenReturn(List.of(new MachineReference(
                UUID.randomUUID(), "MCH-000009", "Line 9 Press", "Assembly", "Plant 3", "UNDER_MAINTENANCE")));
        var contextAdapter = new ForgeOpsChatContextAdapter(workOrders, references,
                Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC));

        String context = contextAdapter.retrieve("Show me assets that require attention", managerId,
                ChatRole.MAINTENANCE_MANAGER, List.of());

        assertTrue(context.contains("11 visible"));
        assertTrue(context.contains("Assets requiring attention based on a non-OPERATIONAL status: 3"));
        assertTrue(context.contains("MCH-000009"));
        assertTrue(context.contains("Additional matching asset records were not included"));
        verify(references).listMachinesForAssistant(30, true);
        verify(references).countMachineStatuses();
        verify(workOrders, never()).countsByStatus();
    }

    @Test
    void followsUpOnThePriorOverdueWorkOrderScope()
    {
        UUID assetId = UUID.randomUUID();
        UUID managerId = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-01T10:00:00Z");
        var overdueOrder = new WorkOrder(UUID.randomUUID(), "WO-00042", assetId, "MCH-000042", "CNC Mill",
                MaintenanceType.CORRECTIVE, "Replace worn spindle bearing", WorkOrderPriority.HIGH,
                UUID.randomUUID(), "Technician One", LocalDate.of(2026, 11, 25), null, null,
                null, null, null, null, null, null, WorkOrderStatus.ASSIGNED, now, now);
        MaintenanceRepositoryPort workOrders = mock(MaintenanceRepositoryPort.class);
        ReferenceRepositoryPort references = mock(ReferenceRepositoryPort.class);
        when(workOrders.countsByStatus()).thenReturn(Map.of(WorkOrderStatus.ASSIGNED, 1L));
        when(workOrders.countOverdueBefore(LocalDate.of(2026, 12, 1), null)).thenReturn(1L);
        when(workOrders.overdueBefore(LocalDate.of(2026, 12, 1), null, 24)).thenReturn(List.of(overdueOrder));
        var contextAdapter = new ForgeOpsChatContextAdapter(workOrders, references,
                Clock.fixed(now, ZoneOffset.UTC));
        List<ChatTurn> history = List.of(new ChatTurn("Show me overdue maintenance tasks",
                "There is one overdue task.", now));

        String context = contextAdapter.retrieve("Which technician is assigned to the first one?", managerId,
                ChatRole.MAINTENANCE_MANAGER, history);

        assertTrue(context.contains("WO-00042"));
        assertTrue(context.contains("Technician One"));
        verify(workOrders).overdueBefore(LocalDate.of(2026, 12, 1), null, 24);
    }

    @Test
    void retrievesUpcomingSchedulesInScheduledDateOrder()
    {
        UUID managerId = UUID.randomUUID();
        MaintenanceRepositoryPort workOrders = mock(MaintenanceRepositoryPort.class);
        ReferenceRepositoryPort references = mock(ReferenceRepositoryPort.class);
        when(workOrders.countsByStatus()).thenReturn(Map.of());
        when(workOrders.search(any(WorkOrderSearch.class)))
                .thenReturn(new PageResult<>(List.of(), 0, 24, 0, 0, true, true));
        var contextAdapter = new ForgeOpsChatContextAdapter(workOrders, references,
                Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC));

        contextAdapter.retrieve("Show upcoming maintenance schedules", managerId, ChatRole.MAINTENANCE_MANAGER,
                List.of());

        verify(workOrders).search(argThat(search -> search.status() == WorkOrderStatus.CREATED
                && search.page().sortBy().equals("scheduledDate") && search.page().ascending()));
        verify(workOrders).search(argThat(search -> search.status() == WorkOrderStatus.ASSIGNED
                && search.page().sortBy().equals("scheduledDate") && search.page().ascending()));
    }
}
