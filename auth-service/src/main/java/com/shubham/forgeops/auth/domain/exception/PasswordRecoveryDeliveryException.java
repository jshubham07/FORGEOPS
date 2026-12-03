package com.shubham.forgeops.auth.domain.exception;

public class PasswordRecoveryDeliveryException extends RuntimeException
{

    public PasswordRecoveryDeliveryException(Throwable cause)
    {
        super("Password recovery email delivery failed.", cause);
    }

}
