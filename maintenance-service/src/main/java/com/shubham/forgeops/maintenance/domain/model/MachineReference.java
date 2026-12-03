package com.shubham.forgeops.maintenance.domain.model;

import java.util.UUID;

public record MachineReference(UUID id, String machineId, String name, String department,
                               String factoryLocation, String status)
{
    public boolean isAvailableForWork()
    {
        return !"INACTIVE".equals(status);
    }
}
