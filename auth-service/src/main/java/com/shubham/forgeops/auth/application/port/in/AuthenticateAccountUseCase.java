package com.shubham.forgeops.auth.application.port.in;

import com.shubham.forgeops.auth.application.dto.LoginResult;

public interface AuthenticateAccountUseCase
{

    LoginResult execute(String email, String password);

}
