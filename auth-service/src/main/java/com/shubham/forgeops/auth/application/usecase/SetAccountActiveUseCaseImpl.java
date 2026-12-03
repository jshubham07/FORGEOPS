package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.port.in.SetAccountActiveUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.UserChangedOutboxPort;
import com.shubham.forgeops.auth.domain.exception.AccountNotFoundException;
import com.shubham.forgeops.auth.domain.model.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class SetAccountActiveUseCaseImpl implements SetAccountActiveUseCase
{

    private final AccountRepositoryPort accountRepository;
    private final UserChangedOutboxPort userChangedOutbox;

    public SetAccountActiveUseCaseImpl(AccountRepositoryPort accountRepository, UserChangedOutboxPort userChangedOutbox)
    {
        this.accountRepository = accountRepository;
        this.userChangedOutbox = userChangedOutbox;
    }

    @Override
    @Transactional
    public AccountView execute(UUID accountId, boolean active, String correlationId)
    {
        Account current = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        Account saved = accountRepository.save(current.withActive(active, Instant.now()));
        userChangedOutbox.enqueue(saved, correlationId);
        return AccountView.from(saved);
    }

}
