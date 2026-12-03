package com.shubham.forgeops.maintenance.application.exception;

public class ChatProviderUnavailableException extends RuntimeException
{
    public ChatProviderUnavailableException(String message)
    {
        super(message);
    }

    public ChatProviderUnavailableException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
