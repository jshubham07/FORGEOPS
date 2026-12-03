package com.shubham.forgeops.auth.application.port.out;

import com.shubham.forgeops.auth.domain.model.Account;

public interface UserChangedOutboxPort
{

    void enqueue(Account account, String correlationId);

}
