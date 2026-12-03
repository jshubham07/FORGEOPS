package com.shubham.forgeops.auth.infrastructure.persistence.repository;

import com.shubham.forgeops.auth.infrastructure.persistence.entity.OtpChallengeJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OtpChallengeJpaRepository extends JpaRepository<OtpChallengeJpaEntity, UUID>
{

    Optional<OtpChallengeJpaEntity> findTopByEmailOrderByRequestedAtDesc(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select challenge from OtpChallengeJpaEntity challenge where challenge.email = :email order by challenge.requestedAt desc")
    List<OtpChallengeJpaEntity> findLatestForUpdate(@Param("email") String email, Pageable pageable);

    @org.springframework.data.jpa.repository.Modifying
    @Query("update OtpChallengeJpaEntity challenge set challenge.consumedAt = CURRENT_TIMESTAMP where challenge.email = :email and challenge.consumedAt is null")
    int invalidateUnconsumedByEmail(@Param("email") String email);

}
