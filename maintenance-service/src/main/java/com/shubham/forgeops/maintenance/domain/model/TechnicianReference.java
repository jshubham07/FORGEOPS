package com.shubham.forgeops.maintenance.domain.model;

import java.util.UUID;

public record TechnicianReference(UUID id, String email, String displayName, String role, boolean active)
{
    public boolean isAssignable()
    {
        return active && "TECHNICIAN".equals(role);
    }
}
