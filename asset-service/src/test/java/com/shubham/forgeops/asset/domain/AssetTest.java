package com.shubham.forgeops.asset.domain;
import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.domain.model.AssetStatus;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class AssetTest
{
    @Test
    void maintenanceEventsUpdateStatusAndLastMaintenanceDateWithoutChangingMachineId()
    {
        Instant now = Instant.parse("2026-11-28T08:00:00Z");
        Asset original = new Asset(UUID.randomUUID(), "MCH-000008", "Lathe", null, null, null, "Machining",
                "Line 3", null, null, null, null, AssetStatus.OPERATIONAL, null, null, now, now);
        Asset started = original.maintenanceStarted(now.plusSeconds(1), now.plusSeconds(1));
        Asset completed = started.maintenanceCompleted(LocalDate.of(2026, 11, 28), now.plusSeconds(4), now.plusSeconds(5));
        assertEquals("MCH-000008", completed.machineId());
        assertEquals(AssetStatus.UNDER_MAINTENANCE, started.status());
        assertEquals(AssetStatus.OPERATIONAL, completed.status());
        assertEquals(LocalDate.of(2026, 11, 28), completed.lastMaintenanceDate());
    }
    @Test
    void inactiveMachineStaysInactiveAfterMaintenanceCompletion()
    {
        Instant now = Instant.now();
        Asset inactive = new Asset(UUID.randomUUID(), "MCH-000009", "Press", null, null, null, "Forming",
                "Line 1", null, null, null, null, AssetStatus.INACTIVE, null, null, now, now);
        assertEquals(AssetStatus.INACTIVE, inactive.maintenanceCompleted(LocalDate.now(), now, now).status());
    }

    @Test
    void olderStartEventCannotUndoACompletedMaintenanceEvent()
    {
        Instant now = Instant.parse("2026-11-28T08:00:00Z");
        Asset original = new Asset(UUID.randomUUID(), "MCH-000010", "Mixer", null, null, null, "Process",
                "Line 2", null, null, null, null, AssetStatus.OPERATIONAL, null, null, now, now);
        Asset completed = original.maintenanceCompleted(LocalDate.now(), now.plusSeconds(60), now.plusSeconds(61));
        Asset staleStart = completed.maintenanceStarted(now.plusSeconds(30), now.plusSeconds(70));
        assertEquals(AssetStatus.OPERATIONAL, staleStart.status());
    }
}
