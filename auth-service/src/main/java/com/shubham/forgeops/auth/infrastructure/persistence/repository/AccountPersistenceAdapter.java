package com.shubham.forgeops.auth.infrastructure.persistence.repository;

import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.domain.enums.Role;
import com.shubham.forgeops.auth.domain.model.Account;
import com.shubham.forgeops.auth.infrastructure.persistence.entity.AccountJpaEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AccountPersistenceAdapter implements AccountRepositoryPort
{

    private final AccountJpaRepository repository;

    public AccountPersistenceAdapter(AccountJpaRepository repository)
    {
        this.repository = repository;
    }

    @Override
    public Optional<Account> findById(UUID id)
    {
        return repository.findById(id).map(AccountJpaEntity::toDomain);
    }

    @Override
    public Optional<Account> findByEmail(String email)
    {
        return repository.findByEmail(email).map(AccountJpaEntity::toDomain);
    }

    @Override
    public boolean existsByEmail(String email)
    {
        return repository.existsByEmail(email);
    }

    @Override
    public long countByRole(Role role)
    {
        return repository.countByRole(role);
    }

    @Override
    public long countInactive()
    {
        return repository.countByActiveFalse();
    }

    @Override
    public long countAll()
    {
        return repository.count();
    }

    @Override
    public List<Account> findAll()
    {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(AccountJpaEntity::toDomain).toList();
    }

    @Override
    public Account save(Account account)
    {
        return repository.save(new AccountJpaEntity(account)).toDomain();
    }

}
