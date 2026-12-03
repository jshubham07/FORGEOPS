package com.shubham.forgeops.auth.infrastructure.security;

import com.shubham.forgeops.auth.application.port.out.OtpGeneratorPort;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class SecureOtpGenerator implements OtpGeneratorPort
{

    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String generateOtp()
    {
        return "%06d".formatted(secureRandom.nextInt(1_000_000));
    }

    @Override
    public String generateResetToken()
    {
        byte[] token = new byte[32];
        secureRandom.nextBytes(token);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(token);
    }

}
