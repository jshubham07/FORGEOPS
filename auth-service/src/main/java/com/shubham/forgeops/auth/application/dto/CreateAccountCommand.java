package com.shubham.forgeops.auth.application.dto;

import com.shubham.forgeops.auth.domain.enums.Role;

public record CreateAccountCommand(
        String email,
        String rawPassword,
        String displayName,
        Role role,
        String correlationId
)
{

}
