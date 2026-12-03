package com.shubham.forgeops.auth.application.dto;

import com.shubham.forgeops.auth.domain.enums.Role;

import java.util.UUID;

public record UpdateAccountCommand(
        UUID accountId,
        String email,
        String displayName,
        Role role,
        String correlationId
)
{

}
