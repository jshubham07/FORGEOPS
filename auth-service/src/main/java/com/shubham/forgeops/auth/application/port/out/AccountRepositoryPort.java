package com.shubham.forgeops.auth.application.port.out;

import com.shubham.forgeops.auth.domain.enums.Role;
import com.shubham.forgeops.auth.domain.model.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepositoryPort
{

    Optional<Account> findById(UUID id);

    Optional<Account> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    long countInactive();

    long countAll();

    List<Account> findAll();

    Account save(Account account);

}
