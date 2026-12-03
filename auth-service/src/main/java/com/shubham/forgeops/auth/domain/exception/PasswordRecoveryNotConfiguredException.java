package com.shubham.forgeops.auth.domain.exception;

public class PasswordRecoveryNotConfiguredException extends RuntimeException
{

    private final String missingConfiguration;

    public PasswordRecoveryNotConfiguredException(String missingConfiguration)
    {
        super("Password recovery configuration is incomplete.");
        this.missingConfiguration = missingConfiguration;
    }

    public String missingConfiguration()
    {
        return missingConfiguration;
    }

}
