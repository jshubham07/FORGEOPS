package com.shubham.forgeops.auth.infrastructure.security;

import com.shubham.forgeops.auth.application.port.out.AuthenticationPort;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class SecurityAuthenticationAdapter implements AuthenticationPort
{

    private final AuthenticationManager authenticationManager;

    public SecurityAuthenticationAdapter(AuthenticationManager authenticationManager)
    {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public void authenticate(String email, String password)
    {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
    }

}
