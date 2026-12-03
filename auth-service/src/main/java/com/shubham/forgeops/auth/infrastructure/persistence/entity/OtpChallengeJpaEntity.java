package com.shubham.forgeops.auth.infrastructure.persistence.entity;

import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "password_recovery_challenges")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OtpChallengeJpaEntity
{

    @Id
    private UUID id;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "otp_hash", nullable = false, length = 128)
    private String otpHash;

    @Column(name = "reset_token_hash", length = 128)
    private String resetTokenHash;

    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "resend_after", nullable = false)
    private Instant resendAfter;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "verified_at")
    private Instant verifiedAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    public OtpChallengeJpaEntity(OtpChallenge challenge)
    {
        this.id = challenge.id();
        this.email = challenge.email();
        this.otpHash = challenge.otpHash();
        this.resetTokenHash = challenge.resetTokenHash();
        this.requestedAt = challenge.requestedAt();
        this.expiresAt = challenge.expiresAt();
        this.resendAfter = challenge.resendAfter();
        this.attempts = challenge.attempts();
        this.verifiedAt = challenge.verifiedAt();
        this.consumedAt = challenge.consumedAt();
    }

    public OtpChallenge toDomain()
    {
        return new OtpChallenge(
                id, email, otpHash, resetTokenHash, requestedAt, expiresAt,
                resendAfter, attempts, verifiedAt, consumedAt
        );
    }

}
