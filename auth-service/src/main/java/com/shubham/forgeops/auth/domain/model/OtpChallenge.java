package com.shubham.forgeops.auth.domain.model;

import java.time.Instant;
import java.util.UUID;

public record OtpChallenge(
        UUID id,
        String email,
        String otpHash,
        String resetTokenHash,
        Instant requestedAt,
        Instant expiresAt,
        Instant resendAfter,
        int attempts,
        Instant verifiedAt,
        Instant consumedAt
)
{

    public boolean isUsableAt(Instant now)
    {
        return consumedAt == null && expiresAt.isAfter(now);
    }

    public OtpChallenge withFailedAttempt(int maximumAttempts, Instant now)
    {
        int updatedAttempts = attempts + 1;
        Instant updatedConsumedAt = updatedAttempts >= maximumAttempts ? now : consumedAt;
        return new OtpChallenge(
                id, email, otpHash, resetTokenHash, requestedAt, expiresAt, resendAfter,
                updatedAttempts, verifiedAt, updatedConsumedAt
        );
    }

    public OtpChallenge markVerified(String updatedResetTokenHash, Instant now)
    {
        return new OtpChallenge(
                id, email, otpHash, updatedResetTokenHash, requestedAt, expiresAt, resendAfter,
                attempts, now, consumedAt
        );
    }

    public OtpChallenge consume(Instant now)
    {
        return new OtpChallenge(
                id, email, otpHash, resetTokenHash, requestedAt, expiresAt, resendAfter,
                attempts, verifiedAt, now
        );
    }

}
