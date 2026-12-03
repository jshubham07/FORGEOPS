package com.shubham.forgeops.auth.application.port.in;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.dto.UpdateAccountCommand;

public interface UpdateAccountUseCase
{

    AccountView execute(UpdateAccountCommand command);

}
