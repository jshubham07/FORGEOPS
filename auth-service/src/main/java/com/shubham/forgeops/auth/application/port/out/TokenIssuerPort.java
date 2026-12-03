package com.shubham.forgeops.auth.application.port.out;

import com.shubham.forgeops.auth.domain.model.Account;

public interface TokenIssuerPort
{

    IssuedToken issue(Account account);

    record IssuedToken(String value, long expiresInSeconds)
    {

    }

}
