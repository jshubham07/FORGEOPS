package com.shubham.forgeops.auth.application.port.out;

public interface AuthenticationPort
{

    void authenticate(String email, String password);

}
