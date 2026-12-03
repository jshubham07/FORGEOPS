package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.OtpVerificationResult;
import com.shubham.forgeops.auth.application.port.in.VerifyPasswordRecoveryOtpUseCase;
import com.shubham.forgeops.auth.application.port.out.OtpChallengeRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpGeneratorPort;
import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

@Service
public class VerifyPasswordRecoveryOtpUseCaseImpl implements VerifyPasswordRecoveryOtpUseCase
{

    private final OtpChallengeRepositoryPort challengeRepository;
    private final OtpGeneratorPort otpGenerator;
    private final OtpHashPort otpHash;
    private final Clock clock;
    private final int maximumAttempts;

    public VerifyPasswordRecoveryOtpUseCaseImpl(
            OtpChallengeRepositoryPort challengeRepository,
            OtpGeneratorPort otpGenerator,
            OtpHashPort otpHash,
            Clock clock,
            @Value("${forgeops.recovery.max-attempts:5}") int maximumAttempts
    )
    {
        this.challengeRepository = challengeRepository;
        this.otpGenerator = otpGenerator;
        this.otpHash = otpHash;
        this.clock = clock;
        this.maximumAttempts = maximumAttempts;
    }

    @Override
    @Transactional
    public OtpVerificationResult execute(String requestedEmail, String otp)
    {
        String email = requestedEmail.trim().toLowerCase(Locale.ROOT);
        Instant now = Instant.now(clock);
        OtpChallenge challenge = challengeRepository.findLatestByEmailForUpdate(email).orElse(null);
        if (challenge == null || !challenge.isUsableAt(now) || challenge.verifiedAt() != null ||
                challenge.attempts() >= maximumAttempts)
        {
            return OtpVerificationResult.rejected();
        }

        if (!otpHash.matches(otp, challenge.otpHash()))
        {
            challengeRepository.save(challenge.withFailedAttempt(maximumAttempts, now));
            return OtpVerificationResult.rejected();
        }

        String resetToken = otpGenerator.generateResetToken();
        challengeRepository.save(challenge.markVerified(otpHash.hash(resetToken), now));
        return new OtpVerificationResult(true, resetToken);
    }

}
