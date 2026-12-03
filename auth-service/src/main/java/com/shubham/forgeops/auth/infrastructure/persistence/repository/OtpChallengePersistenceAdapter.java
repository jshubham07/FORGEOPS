package com.shubham.forgeops.auth.infrastructure.persistence.repository;

import com.shubham.forgeops.auth.application.port.out.OtpChallengeRepositoryPort;
import com.shubham.forgeops.auth.domain.model.OtpChallenge;
import com.shubham.forgeops.auth.infrastructure.persistence.entity.OtpChallengeJpaEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.util.Optional;

@Repository
public class OtpChallengePersistenceAdapter implements OtpChallengeRepositoryPort
{

    private final OtpChallengeJpaRepository repository;
    private final JdbcTemplate jdbcTemplate;

    public OtpChallengePersistenceAdapter(OtpChallengeJpaRepository repository, JdbcTemplate jdbcTemplate)
    {
        this.repository = repository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<OtpChallenge> findLatestByEmail(String email)
    {
        return repository.findTopByEmailOrderByRequestedAtDesc(email).map(OtpChallengeJpaEntity::toDomain);
    }

    @Override
    public Optional<OtpChallenge> findLatestByEmailForUpdate(String email)
    {
        return repository.findLatestForUpdate(email, PageRequest.of(0, 1)).stream()
                .findFirst()
                .map(OtpChallengeJpaEntity::toDomain);
    }

    @Override
    @Transactional
    public void acquireEmailLock(String email)
    {
        jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "select pg_advisory_xact_lock(hashtextextended(?, 1))"))
            {
                statement.setString(1, email);
                statement.execute();
            }
            return null;
        });
    }

    @Override
    public void invalidateUnconsumedByEmail(String email)
    {
        repository.invalidateUnconsumedByEmail(email);
    }

    @Override
    public OtpChallenge save(OtpChallenge challenge)
    {
        return repository.save(new OtpChallengeJpaEntity(challenge)).toDomain();
    }

}
