package com.shubham.forgeops.auth.application.port.out;

import com.shubham.forgeops.auth.domain.model.OtpChallenge;

import java.util.Optional;

public interface OtpChallengeRepositoryPort
{

    Optional<OtpChallenge> findLatestByEmail(String email);

    Optional<OtpChallenge> findLatestByEmailForUpdate(String email);

    void acquireEmailLock(String email);

    void invalidateUnconsumedByEmail(String email);

    OtpChallenge save(OtpChallenge challenge);

}
