package com.shubham.forgeops.auth.infrastructure.persistence.repository;

import com.shubham.forgeops.auth.domain.enums.Role;
import com.shubham.forgeops.auth.infrastructure.persistence.entity.AccountJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountJpaRepository extends JpaRepository<AccountJpaEntity, UUID>
{

    Optional<AccountJpaEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    long countByActiveFalse();

    List<AccountJpaEntity> findAllByOrderByCreatedAtDesc();

}
