package com.shubham.forgeops.auth.application.dto;

import com.shubham.forgeops.auth.domain.model.Account;

public record LoginResult(Account account, String jwt, long expiresInSeconds)
{

}
