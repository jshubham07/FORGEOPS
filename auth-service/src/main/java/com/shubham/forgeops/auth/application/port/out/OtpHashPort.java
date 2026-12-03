package com.shubham.forgeops.auth.application.port.out;

public interface OtpHashPort
{

    boolean isConfigured();

    String hash(String value);

    boolean matches(String value, String expectedHash);

}
