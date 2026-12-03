package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.TechnicianReference;
import java.util.UUID;

public interface RecordUserChangedUseCase
{
    void execute(UUID eventId, TechnicianReference reference);
}
