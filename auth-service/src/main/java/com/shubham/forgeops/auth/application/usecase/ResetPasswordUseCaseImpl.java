package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.port.in.ResetPasswordUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpChallengeRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import com.shubham.forgeops.auth.application.port.out.PasswordHasherPort;
import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

@Service
public class ResetPasswordUseCaseImpl implements ResetPasswordUseCase
{

    private final AccountRepositoryPort accountRepository;
    private final OtpChallengeRepositoryPort challengeRepository;
    private final OtpHashPort otpHash;
    private final PasswordHasherPort passwordHasher;
    private final Clock clock;

    public ResetPasswordUseCaseImpl(
            AccountRepositoryPort accountRepository,
            OtpChallengeRepositoryPort challengeRepository,
            OtpHashPort otpHash,
            PasswordHasherPort passwordHasher,
            Clock clock
    )
    {
        this.accountRepository = accountRepository;
        this.challengeRepository = challengeRepository;
        this.otpHash = otpHash;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public boolean execute(String requestedEmail, String resetToken, String newPassword)
    {
        String email = requestedEmail.trim().toLowerCase(Locale.ROOT);
        Instant now = Instant.now(clock);
        OtpChallenge challenge = challengeRepository.findLatestByEmailForUpdate(email).orElse(null);
        if (challenge == null || !challenge.isUsableAt(now) || challenge.verifiedAt() == null ||
                challenge.resetTokenHash() == null || !otpHash.matches(resetToken, challenge.resetTokenHash()))
        {
            return false;
        }

        var account = accountRepository.findByEmail(email).orElse(null);
        if (account == null)
        {
            return false;
        }

        accountRepository.save(account.withPasswordHash(passwordHasher.hash(newPassword), now));
        challengeRepository.save(challenge.consume(now));
        return true;
    }

}
