package com.shubham.forgeops.auth.application;

import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpChallengeRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import com.shubham.forgeops.auth.application.port.out.PasswordHasherPort;
import com.shubham.forgeops.auth.application.usecase.ResetPasswordUseCaseImpl;
import com.shubham.forgeops.auth.domain.enums.Role;
import com.shubham.forgeops.auth.domain.model.Account;
import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ResetPasswordUseCaseTest
{

    @Test
    void changesPasswordOnlyAfterAValidOneTimeResetToken()
    {
        Instant now = Instant.parse("2026-12-01T06:00:00Z");
        OtpChallengeRepositoryPort challenges = mock(OtpChallengeRepositoryPort.class);
        AccountRepositoryPort accounts = mock(AccountRepositoryPort.class);
        OtpHashPort otpHash = mock(OtpHashPort.class);
        PasswordHasherPort passwordHasher = mock(PasswordHasherPort.class);
        OtpChallenge challenge = new OtpChallenge(
                UUID.randomUUID(),
                "admin@example.test",
                "otp-hash",
                "reset-token-hash",
                now.minusSeconds(30),
                now.plusSeconds(600),
                now,
                0,
                now.minusSeconds(10),
                null
        );
        Account account = new Account(
                UUID.randomUUID(),
                "admin@example.test",
                "old-bcrypt-hash",
                "Admin",
                Role.ADMIN,
                true,
                now.minusSeconds(3600),
                now.minusSeconds(60)
        );
        when(challenges.findLatestByEmailForUpdate("admin@example.test")).thenReturn(Optional.of(challenge));
        when(otpHash.matches("one-time-reset-token", "reset-token-hash")).thenReturn(true);
        when(accounts.findByEmail("admin@example.test")).thenReturn(Optional.of(account));
        when(passwordHasher.hash("new-password-for-test")).thenReturn("new-bcrypt-hash");
        when(accounts.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(challenges.save(any(OtpChallenge.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ResetPasswordUseCaseImpl useCase = new ResetPasswordUseCaseImpl(
                accounts,
                challenges,
                otpHash,
                passwordHasher,
                Clock.fixed(now, ZoneOffset.UTC)
        );

        assertTrue(useCase.execute(" ADMIN@EXAMPLE.TEST ", "one-time-reset-token", "new-password-for-test"));

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accounts).save(accountCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals("new-bcrypt-hash", accountCaptor.getValue().passwordHash());
        ArgumentCaptor<OtpChallenge> challengeCaptor = ArgumentCaptor.forClass(OtpChallenge.class);
        verify(challenges).save(challengeCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(now, challengeCaptor.getValue().consumedAt());
    }

    @Test
    void rejectsInvalidResetTokenWithoutChangingAccount()
    {
        Instant now = Instant.parse("2026-12-01T06:00:00Z");
        OtpChallengeRepositoryPort challenges = mock(OtpChallengeRepositoryPort.class);
        AccountRepositoryPort accounts = mock(AccountRepositoryPort.class);
        OtpHashPort otpHash = mock(OtpHashPort.class);
        PasswordHasherPort passwordHasher = mock(PasswordHasherPort.class);
        OtpChallenge challenge = new OtpChallenge(
                UUID.randomUUID(), "admin@example.test", "otp-hash", "stored-hash",
                now.minusSeconds(10), now.plusSeconds(600), now, 0, now, null
        );
        when(challenges.findLatestByEmailForUpdate("admin@example.test")).thenReturn(Optional.of(challenge));
        when(otpHash.matches("wrong-token", "stored-hash")).thenReturn(false);
        ResetPasswordUseCaseImpl useCase = new ResetPasswordUseCaseImpl(
                accounts,
                challenges,
                otpHash,
                passwordHasher,
                Clock.fixed(now, ZoneOffset.UTC)
        );

        assertFalse(useCase.execute("admin@example.test", "wrong-token", "new-password-for-test"));

        verify(accounts, never()).save(any(Account.class));
        verify(challenges, never()).save(any(OtpChallenge.class));
        verify(passwordHasher, never()).hash(any());
    }

}
