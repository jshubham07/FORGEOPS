package com.shubham.forgeops.auth.application;

import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpChallengeRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.OtpDeliveryPort;
import com.shubham.forgeops.auth.application.port.out.OtpGeneratorPort;
import com.shubham.forgeops.auth.application.port.out.OtpHashPort;
import com.shubham.forgeops.auth.application.usecase.RequestPasswordRecoveryUseCaseImpl;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RequestPasswordRecoveryUseCaseTest
{

    @Test
    void hashesOtpAndSendsItOnlyForTheNormalizedExistingAccount()
    {
        Instant now = Instant.parse("2026-12-01T06:00:00Z");
        AccountRepositoryPort accounts = mock(AccountRepositoryPort.class);
        OtpChallengeRepositoryPort challenges = mock(OtpChallengeRepositoryPort.class);
        OtpDeliveryPort delivery = mock(OtpDeliveryPort.class);
        OtpGeneratorPort generator = mock(OtpGeneratorPort.class);
        OtpHashPort otpHash = mock(OtpHashPort.class);
        Account account = new Account(
                UUID.randomUUID(),
                "admin@example.test",
                "existing-hash",
                "Admin",
                Role.ADMIN,
                true,
                now,
                now
        );
        when(delivery.isConfigured()).thenReturn(true);
        when(otpHash.isConfigured()).thenReturn(true);
        when(accounts.findByEmail("admin@example.test")).thenReturn(Optional.of(account));
        when(challenges.findLatestByEmail("admin@example.test")).thenReturn(Optional.empty());
        when(generator.generateOtp()).thenReturn("381642");
        when(otpHash.hash("381642")).thenReturn("hashed-otp");
        when(challenges.save(any(OtpChallenge.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RequestPasswordRecoveryUseCaseImpl useCase = new RequestPasswordRecoveryUseCaseImpl(
                accounts,
                challenges,
                delivery,
                generator,
                otpHash,
                Clock.fixed(now, ZoneOffset.UTC),
                10,
                60
        );

        useCase.execute(" ADMIN@EXAMPLE.TEST ");

        ArgumentCaptor<OtpChallenge> challengeCaptor = ArgumentCaptor.forClass(OtpChallenge.class);
        verify(challenges).save(challengeCaptor.capture());
        assertEquals("admin@example.test", challengeCaptor.getValue().email());
        assertEquals("hashed-otp", challengeCaptor.getValue().otpHash());
        assertEquals(now.plusSeconds(600), challengeCaptor.getValue().expiresAt());
        verify(delivery).sendOtp("admin@example.test", "381642", now.plusSeconds(600));
    }

}
