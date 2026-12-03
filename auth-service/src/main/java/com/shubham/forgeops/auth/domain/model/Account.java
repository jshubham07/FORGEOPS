package com.shubham.forgeops.auth.domain.model;

import com.shubham.forgeops.auth.domain.enums.Role;

import java.time.Instant;
import java.util.UUID;

public record Account(
        UUID id,
        String email,
        String passwordHash,
        String displayName,
        Role role,
        boolean active,
        Instant createdAt,
        Instant updatedAt
)
{

    public Account withProfile(String updatedEmail, String updatedDisplayName, Role updatedRole, Instant now)
    {
        return new Account(id, updatedEmail, passwordHash, updatedDisplayName, updatedRole, active, createdAt, now);
    }

    public Account withActive(boolean isActive, Instant now)
    {
        return new Account(id, email, passwordHash, displayName, role, isActive, createdAt, now);
    }

    public Account withPasswordHash(String updatedPasswordHash, Instant now)
    {
        return new Account(id, email, updatedPasswordHash, displayName, role, active, createdAt, now);
    }

}
