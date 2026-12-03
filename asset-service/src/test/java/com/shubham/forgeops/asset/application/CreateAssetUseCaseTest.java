package com.shubham.forgeops.asset.application;
import com.shubham.forgeops.asset.application.dto.CreateAssetCommand;
import com.shubham.forgeops.asset.application.port.out.AssetChangedOutboxPort;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.application.usecase.CreateAssetUseCaseImpl;
import com.shubham.forgeops.asset.domain.model.Asset;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
class CreateAssetUseCaseTest
{
    @Test
    void assignsTheNextHumanReadableMachineIdAndQueuesAnEvent()
    {
        var repository = mock(AssetRepositoryPort.class);
        var outbox = mock(AssetChangedOutboxPort.class);
        when(repository.nextMachineNumber()).thenReturn(42L);
        when(repository.save(any(Asset.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var clock = Clock.fixed(Instant.parse("2026-11-28T08:00:00Z"), ZoneOffset.UTC);
        var useCase = new CreateAssetUseCaseImpl(repository, outbox, clock);
        var result = useCase.execute(new CreateAssetCommand("CNC Lathe", "Acme", "L-8", "SN-420", "Machining",
                "Hall A", null, null, null, "Turning center"), "correlation-1");
        assertEquals("MCH-000042", result.machineId());
        verify(outbox).enqueue(result, "correlation-1");
    }
}
