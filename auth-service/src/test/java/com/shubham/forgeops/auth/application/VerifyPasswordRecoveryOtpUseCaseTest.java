package com.shubham.forgeops.auth.application;

import com.shubham.forgeops.auth.application.port.out.OtpChallengeRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpGeneratorPort;
import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import com.shubham.forgeops.auth.application.usecase.VerifyPasswordRecoveryOtpUseCaseImpl;
import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VerifyPasswordRecoveryOtpUseCaseTest
{

    @Test
    void acceptsValidOtpAndStoresOnlyTheHashedResetToken()
    {
        Instant now = Instant.parse("2026-12-01T06:00:00Z");
        OtpChallengeRepositoryPort challenges = mock(OtpChallengeRepositoryPort.class);
        OtpGeneratorPort generator = mock(OtpGeneratorPort.class);
        OtpHashPort otpHash = mock(OtpHashPort.class);
        OtpChallenge challenge = challenge(now, 0, now.plusSeconds(600));
        when(challenges.findLatestByEmailForUpdate("admin@example.test")).thenReturn(Optional.of(challenge));
        when(otpHash.matches("381642", "stored-otp-hash")).thenReturn(true);
        when(generator.generateResetToken()).thenReturn("one-time-reset-token");
        when(otpHash.hash("one-time-reset-token")).thenReturn("stored-reset-token-hash");
        when(challenges.save(any(OtpChallenge.class))).thenAnswer(invocation -> invocation.getArgument(0));
        VerifyPasswordRecoveryOtpUseCaseImpl useCase = useCase(challenges, generator, otpHash, now, 5);

        var result = useCase.execute(" ADMIN@EXAMPLE.TEST ", "381642");

        assertTrue(result.verified());
        assertEquals("one-time-reset-token", result.resetToken());
        ArgumentCaptor<OtpChallenge> captor = ArgumentCaptor.forClass(OtpChallenge.class);
        verify(challenges).save(captor.capture());
        assertEquals("stored-reset-token-hash", captor.getValue().resetTokenHash());
        assertEquals(now, captor.getValue().verifiedAt());
    }

    @Test
    void rejectsIncorrectOtpAndRecordsAnAttempt()
    {
        Instant now = Instant.parse("2026-12-01T06:00:00Z");
        OtpChallengeRepositoryPort challenges = mock(OtpChallengeRepositoryPort.class);
        OtpGeneratorPort generator = mock(OtpGeneratorPort.class);
        OtpHashPort otpHash = mock(OtpHashPort.class);
        when(challenges.findLatestByEmailForUpdate("admin@example.test"))
                .thenReturn(Optional.of(challenge(now, 0, now.plusSeconds(600))));
        when(otpHash.matches("000000", "stored-otp-hash")).thenReturn(false);
        when(challenges.save(any(OtpChallenge.class))).thenAnswer(invocation -> invocation.getArgument(0));
        VerifyPasswordRecoveryOtpUseCaseImpl useCase = useCase(challenges, generator, otpHash, now, 5);

        var result = useCase.execute("admin@example.test", "000000");

        assertFalse(result.verified());
        ArgumentCaptor<OtpChallenge> captor = ArgumentCaptor.forClass(OtpChallenge.class);
        verify(challenges).save(captor.capture());
        assertEquals(1, captor.getValue().attempts());
        verify(generator, never()).generateResetToken();
    }

    @Test
    void rejectsExpiredAndExhaustedChallengesBeforeHashing()
    {
        Instant now = Instant.parse("2026-12-01T06:00:00Z");
        for (OtpChallenge challenge : new OtpChallenge[]{
                challenge(now, 0, now),
                challenge(now, 5, now.plusSeconds(600))
        })
        {
            OtpChallengeRepositoryPort challenges = mock(OtpChallengeRepositoryPort.class);
            OtpGeneratorPort generator = mock(OtpGeneratorPort.class);
            OtpHashPort otpHash = mock(OtpHashPort.class);
            when(challenges.findLatestByEmailForUpdate("admin@example.test")).thenReturn(Optional.of(challenge));
            VerifyPasswordRecoveryOtpUseCaseImpl useCase = useCase(challenges, generator, otpHash, now, 5);

            assertFalse(useCase.execute("admin@example.test", "381642").verified());

            verify(otpHash, never()).matches(any(), any());
            verify(challenges, never()).save(any());
        }
    }

    private static VerifyPasswordRecoveryOtpUseCaseImpl useCase(
            OtpChallengeRepositoryPort challenges,
            OtpGeneratorPort generator,
            OtpHashPort otpHash,
            Instant now,
            int maximumAttempts
    )
    {
        return new VerifyPasswordRecoveryOtpUseCaseImpl(
                challenges,
                generator,
                otpHash,
                Clock.fixed(now, ZoneOffset.UTC),
                maximumAttempts
        );
    }

    private static OtpChallenge challenge(Instant now, int attempts, Instant expiresAt)
    {
        return new OtpChallenge(
                UUID.randomUUID(),
                "admin@example.test",
                "stored-otp-hash",
                null,
                now.minusSeconds(1),
                expiresAt,
                now,
                attempts,
                null,
                null
        );
    }

}
