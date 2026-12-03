package com.shubham.forgeops.auth.application.port.in;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.dto.CreateAccountCommand;

public interface CreateAccountUseCase
{

    AccountView execute(CreateAccountCommand command);

}
