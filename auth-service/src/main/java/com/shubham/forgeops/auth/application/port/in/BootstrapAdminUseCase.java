package com.shubham.forgeops.auth.application.port.in;

public interface BootstrapAdminUseCase
{

    boolean execute(String email, String password, String displayName);

}
