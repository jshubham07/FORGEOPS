package com.shubham.forgeops.maintenance.application.exception;

public class ChatContextUnavailableException extends RuntimeException
{
    public ChatContextUnavailableException(String message, Throwable cause)
    {
        super(message, cause);
    }
}
