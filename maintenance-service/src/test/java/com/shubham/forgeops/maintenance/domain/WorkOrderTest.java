package com.shubham.forgeops.maintenance.domain;
import com.shubham.forgeops.maintenance.domain.model.MaintenanceType;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderPriority;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class WorkOrderTest
{
    @Test
    void technicianMustOwnTheAssignedOrderAndManagerMustReviewSubmission()
    {
        Instant now = Instant.parse("2026-11-28T08:00:00Z");
        UUID technicianId = UUID.randomUUID();
        WorkOrder assigned = assignedOrder(technicianId, now);
        assertThrows(IllegalStateException.class, () -> assigned.start(UUID.randomUUID(), now));
        WorkOrder started = assigned.start(technicianId, now.plusSeconds(1));
        WorkOrder submitted = started.submit(technicianId, "Replaced worn bearing", "Bearing 6205", null,
                null, "Test run completed", now.plusSeconds(120));
        assertEquals(WorkOrderStatus.SUBMITTED_FOR_REVIEW, submitted.status());
        WorkOrder returned = submitted.returnForRework("Record vibration reading", now.plusSeconds(180));
        assertEquals(WorkOrderStatus.IN_PROGRESS, returned.status());
        assertEquals("Replaced worn bearing", returned.workPerformed());
        WorkOrder resubmitted = returned.submit(technicianId, "Replaced bearing and recorded vibration at 1.2 mm/s",
                "Bearing 6205", null, null, "Run within normal range", now.plusSeconds(240));
        WorkOrder completed = resubmitted.approve("Inspection passed", now.plusSeconds(300));
        assertEquals(WorkOrderStatus.COMPLETED, completed.status());
        assertEquals(now.plusSeconds(300), completed.completedAt());
    }

    @Test
    void invalidTransitionsAndEmptyReturnExplanationsAreRejected()
    {
        Instant now = Instant.parse("2026-11-28T08:00:00Z");
        WorkOrder assigned = assignedOrder(UUID.randomUUID(), now);
        assertThrows(IllegalStateException.class, () -> assigned.approve("", now));
        WorkOrder submitted = assigned.start(assigned.technicianId(), now).submit(assigned.technicianId(),
                "Inspected", null, null, null, null, now.plusSeconds(1));
        assertThrows(IllegalArgumentException.class, () -> submitted.returnForRework(" ", now.plusSeconds(2)));
    }

    @Test
    void managerCanUpdateDetailsBeforeWorkStartsButNotAfter()
    {
        Instant now = Instant.parse("2026-11-28T08:00:00Z");
        WorkOrder assigned = assignedOrder(UUID.randomUUID(), now);
        WorkOrder updated = assigned.updateDetails(MaintenanceType.PREVENTIVE, "  Inspect bearing  ",
                WorkOrderPriority.MEDIUM, LocalDate.of(2026, 12, 1), now.plusSeconds(10));
        assertEquals("Inspect bearing", updated.description());
        assertEquals(WorkOrderStatus.ASSIGNED, updated.status());
        assertEquals(assigned.technicianId(), updated.technicianId());
        assertEquals(LocalDate.of(2026, 12, 1), updated.scheduledDate());
        WorkOrder started = assigned.start(assigned.technicianId(), now.plusSeconds(20));
        assertThrows(IllegalStateException.class, () -> started.updateDetails(MaintenanceType.CORRECTIVE,
                "Already started", WorkOrderPriority.HIGH, null, now.plusSeconds(30)));
    }

    private WorkOrder assignedOrder(UUID technicianId, Instant now)
    {
        return new WorkOrder(UUID.randomUUID(), "WO-000001", UUID.randomUUID(), "MCH-000001", "CNC lathe",
                MaintenanceType.CORRECTIVE, "Investigate abnormal vibration", WorkOrderPriority.HIGH,
                technicianId, "Ravi Kumar", LocalDate.of(2026, 11, 28), null, null, null, null, null, null,
                null, null, WorkOrderStatus.ASSIGNED, now, now);
    }
}
