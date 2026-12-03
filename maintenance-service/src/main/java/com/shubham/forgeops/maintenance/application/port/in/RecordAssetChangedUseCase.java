package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import java.util.UUID;

public interface RecordAssetChangedUseCase
{
    void execute(UUID eventId, MachineReference reference);
}
