package com.shubham.forgeops.auth.application.port.in;

public interface RequestPasswordRecoveryUseCase
{

    void execute(String email);

}
