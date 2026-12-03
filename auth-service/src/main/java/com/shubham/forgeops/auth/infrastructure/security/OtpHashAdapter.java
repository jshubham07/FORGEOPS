package com.shubham.forgeops.auth.infrastructure.security;

import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@Component
public class OtpHashAdapter implements OtpHashPort
{

    private final String encodedPepper;

    public OtpHashAdapter(@Value("${forgeops.recovery.otp-hash-pepper:}") String encodedPepper)
    {
        this.encodedPepper = encodedPepper == null ? "" : encodedPepper.trim();
        if (!isConfigured())
        {
            throw new IllegalStateException(
                    "OTP_HASH_PEPPER must be Base64-encoded and decode to at least 32 bytes."
            );
        }
    }

    @Override
    public boolean isConfigured()
    {
        try
        {
            return Base64.getDecoder().decode(encodedPepper).length >= 32;
        }
        catch (IllegalArgumentException exception)
        {
            return false;
        }
    }

    @Override
    public String hash(String value)
    {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hmac(value));
    }

    @Override
    public boolean matches(String value, String expectedHash)
    {
        byte[] expected;
        try
        {
            expected = Base64.getUrlDecoder().decode(expectedHash);
        }
        catch (IllegalArgumentException exception)
        {
            return false;
        }
        return MessageDigest.isEqual(hmac(value), expected);
    }

    private byte[] hmac(String value)
    {
        byte[] key;
        try
        {
            key = Base64.getDecoder().decode(encodedPepper);
        }
        catch (IllegalArgumentException exception)
        {
            throw new IllegalStateException("OTP_HASH_PEPPER must be Base64-encoded and at least 32 bytes.", exception);
        }
        if (key.length < 32)
        {
            throw new IllegalStateException("OTP_HASH_PEPPER must decode to at least 32 bytes.");
        }

        try
        {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        }
        catch (Exception exception)
        {
            throw new IllegalStateException("Unable to hash a password recovery value.", exception);
        }
    }

}
