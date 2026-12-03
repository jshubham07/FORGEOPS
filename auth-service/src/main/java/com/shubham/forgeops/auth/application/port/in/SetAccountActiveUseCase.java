package com.shubham.forgeops.auth.application.port.in;

import com.shubham.forgeops.auth.application.dto.AccountView;

import java.util.UUID;

public interface SetAccountActiveUseCase
{

    AccountView execute(UUID accountId, boolean active, String correlationId);

}
