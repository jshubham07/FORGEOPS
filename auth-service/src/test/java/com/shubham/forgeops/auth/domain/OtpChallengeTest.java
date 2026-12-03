package com.shubham.forgeops.auth.domain;
import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class OtpChallengeTest
{
    @Test
    void challengeExpiresAndConsumesAfterTheAttemptLimit()
    {
        Instant now = Instant.parse("2026-11-28T08:00:00Z");
        OtpChallenge challenge = new OtpChallenge(UUID.randomUUID(), "user@example.test", "hash", null,
                now, now.plusSeconds(60), now, 0, null, null);
        assertTrue(challenge.isUsableAt(now));
        var exhausted = challenge.withFailedAttempt(1, now.plusSeconds(2));
        assertFalse(exhausted.isUsableAt(now.plusSeconds(2)));
        assertFalse(challenge.isUsableAt(now.plusSeconds(60)));
    }
}
