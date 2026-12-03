package com.shubham.forgeops.auth.application.port.out;

import java.time.Instant;

public interface OtpDeliveryPort
{

    boolean isConfigured();

    void sendOtp(String email, String otp, Instant expiresAt);

}
