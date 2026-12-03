package com.shubham.forgeops.auth.web.dto.response;

import com.shubham.forgeops.auth.application.dto.AccountView;

import java.util.UUID;

public record LoginResponse(
        UUID userId,
        String displayName,
        String role,
        long expiresInSeconds
)
{

    public static LoginResponse from(AccountView account, long expiresInSeconds)
    {
        return new LoginResponse(account.id(), account.displayName(), account.role().name(), expiresInSeconds);
    }

}
