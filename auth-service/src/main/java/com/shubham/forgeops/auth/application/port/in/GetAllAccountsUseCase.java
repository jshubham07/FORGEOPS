package com.shubham.forgeops.auth.application.port.in;

import com.shubham.forgeops.auth.application.dto.AccountView;

import java.util.List;

public interface GetAllAccountsUseCase
{

    List<AccountView> execute();

}
