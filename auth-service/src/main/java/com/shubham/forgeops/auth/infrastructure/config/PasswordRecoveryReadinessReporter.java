package com.shubham.forgeops.auth.infrastructure.config;

import com.shubham.forgeops.auth.application.port.out.OtpDeliveryPort;
import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class PasswordRecoveryReadinessReporter
{

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordRecoveryReadinessReporter.class);

    private final OtpHashPort otpHash;
    private final OtpDeliveryPort otpDelivery;
    private final Environment environment;

    public PasswordRecoveryReadinessReporter(
            OtpHashPort otpHash,
            OtpDeliveryPort otpDelivery,
            Environment environment
    )
    {
        this.otpHash = otpHash;
        this.otpDelivery = otpDelivery;
        this.environment = environment;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void reportReadiness()
    {
        boolean hashingConfigured = otpHash.isConfigured();
        boolean smtpSettingsPresent = otpDelivery.isConfigured();
        boolean encryptionKeyLoaded = hasBase64Length(environment.getProperty("forgeops.encryption.aes-key"), 32);
        boolean jwtSecretLoaded = hasMinimumBase64Length(environment.getProperty("forgeops.security.jwt.secret"), 32);
        boolean otpPepperLoaded = hasMinimumBase64Length(
                environment.getProperty("forgeops.recovery.otp-hash-pepper"),
                32
        ) && hashingConfigured;
        if (hashingConfigured && smtpSettingsPresent)
        {
            LOGGER.info(
                    "Auth runtime configuration: fieldEncryptionKeyLoaded={}, jwtSecretLoaded={}, otpHashConfigured={}, otpPepperLoaded={}, smtpSettingsPresent={}. SMTP delivery still requires a successful send.",
                    encryptionKeyLoaded,
                    jwtSecretLoaded,
                    hashingConfigured,
                    otpPepperLoaded,
                    smtpSettingsPresent
            );
            return;
        }

        LOGGER.warn(
                "Auth runtime configuration: fieldEncryptionKeyLoaded={}, jwtSecretLoaded={}, otpHashConfigured={}, otpPepperLoaded={}, smtpSettingsPresent={}.",
                encryptionKeyLoaded,
                jwtSecretLoaded,
                hashingConfigured,
                otpPepperLoaded,
                smtpSettingsPresent
        );
    }

    private static boolean hasBase64Length(String encodedValue, int expectedLength)
    {
        return decodedLength(encodedValue) == expectedLength;
    }

    private static boolean hasMinimumBase64Length(String encodedValue, int minimumLength)
    {
        return decodedLength(encodedValue) >= minimumLength;
    }

    private static int decodedLength(String encodedValue)
    {
        if (encodedValue == null || encodedValue.isBlank())
        {
            return -1;
        }
        try
        {
            return java.util.Base64.getDecoder().decode(encodedValue.trim()).length;
        }
        catch (IllegalArgumentException exception)
        {
            return -1;
        }
    }

}
