package com.shubham.forgeops.auth.application.dto;

import com.shubham.forgeops.auth.domain.enums.Role;
import com.shubham.forgeops.auth.domain.model.Account;

import java.time.Instant;
import java.util.UUID;

public record AccountView(
        UUID id,
        String email,
        String displayName,
        Role role,
        boolean active,
        Instant createdAt,
        Instant updatedAt
)
{

    public static AccountView from(Account account)
    {
        return new AccountView(
                account.id(),
                account.email(),
                account.displayName(),
                account.role(),
                account.active(),
                account.createdAt(),
                account.updatedAt()
        );
    }

}
