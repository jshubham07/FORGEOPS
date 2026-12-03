package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.port.in.RequestPasswordRecoveryUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpChallengeRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpDeliveryPort;
import com.shubham.forgeops.auth.application.port.out.OtpGeneratorPort;
import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import com.shubham.forgeops.auth.domain.exception.PasswordRecoveryNotConfiguredException;
import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Service
public class RequestPasswordRecoveryUseCaseImpl implements RequestPasswordRecoveryUseCase
{

    private final AccountRepositoryPort accountRepository;
    private final OtpChallengeRepositoryPort challengeRepository;
    private final OtpDeliveryPort otpDelivery;
    private final OtpGeneratorPort otpGenerator;
    private final OtpHashPort otpHash;
    private final Clock clock;
    private final long expiryMinutes;
    private final long cooldownSeconds;

    public RequestPasswordRecoveryUseCaseImpl(
            AccountRepositoryPort accountRepository,
            OtpChallengeRepositoryPort challengeRepository,
            OtpDeliveryPort otpDelivery,
            OtpGeneratorPort otpGenerator,
            OtpHashPort otpHash,
            Clock clock,
            @Value("${forgeops.recovery.otp-minutes:10}") long expiryMinutes,
            @Value("${forgeops.recovery.resend-cooldown-seconds:60}") long cooldownSeconds
    )
    {
        this.accountRepository = accountRepository;
        this.challengeRepository = challengeRepository;
        this.otpDelivery = otpDelivery;
        this.otpGenerator = otpGenerator;
        this.otpHash = otpHash;
        this.clock = clock;
        this.expiryMinutes = expiryMinutes;
        this.cooldownSeconds = cooldownSeconds;
    }

    @Override
    @Transactional
    public void execute(String requestedEmail)
    {
        if (!otpHash.isConfigured())
        {
            throw new PasswordRecoveryNotConfiguredException("OTP_HASH_PEPPER");
        }
        if (!otpDelivery.isConfigured())
        {
            throw new PasswordRecoveryNotConfiguredException(
                    "SMTP_HOST, SMTP_PORT, SMTP_USERNAME, SMTP_PASSWORD, and OTP_FROM"
            );
        }

        String email = requestedEmail.trim().toLowerCase(Locale.ROOT);
        Instant now = Instant.now(clock);
        challengeRepository.acquireEmailLock(email);
        var latestChallenge = challengeRepository.findLatestByEmail(email);
        if (latestChallenge.isPresent() && latestChallenge.get().resendAfter().isAfter(now))
        {
            return;
        }

        boolean accountExists = accountRepository.findByEmail(email).isPresent();
        challengeRepository.invalidateUnconsumedByEmail(email);
        String otp = otpGenerator.generateOtp();
        Instant expiresAt = now.plus(expiryMinutes, ChronoUnit.MINUTES);
        challengeRepository.save(new OtpChallenge(
                UUID.randomUUID(),
                email,
                otpHash.hash(otp),
                null,
                now,
                expiresAt,
                now.plus(cooldownSeconds, ChronoUnit.SECONDS),
                0,
                null,
                null
        ));

        if (accountExists)
        {
            otpDelivery.sendOtp(email, otp, expiresAt);
        }
    }

}
