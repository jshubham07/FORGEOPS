package com.shubham.forgeops.auth.application.port.out;

public interface OtpGeneratorPort
{

    String generateOtp();

    String generateResetToken();

}
