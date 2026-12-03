package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.dto.UpdateAccountCommand;
import com.shubham.forgeops.auth.application.port.in.UpdateAccountUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.UserChangedOutboxPort;
import com.shubham.forgeops.auth.domain.exception.AccountNotFoundException;
import com.shubham.forgeops.auth.domain.exception.DuplicateAccountException;
import com.shubham.forgeops.auth.domain.model.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class UpdateAccountUseCaseImpl implements UpdateAccountUseCase
{

    private final AccountRepositoryPort accountRepository;
    private final UserChangedOutboxPort userChangedOutbox;

    public UpdateAccountUseCaseImpl(AccountRepositoryPort accountRepository, UserChangedOutboxPort userChangedOutbox)
    {
        this.accountRepository = accountRepository;
        this.userChangedOutbox = userChangedOutbox;
    }

    @Override
    @Transactional
    public AccountView execute(UpdateAccountCommand command)
    {
        if (command.role() == com.shubham.forgeops.auth.domain.enums.Role.ADMIN)
        {
            throw new IllegalArgumentException("Admin roles can only be assigned through the one-time bootstrap.");
        }
        Account current = accountRepository.findById(command.accountId())
                .orElseThrow(() -> new AccountNotFoundException(command.accountId()));
        String email = command.email().trim().toLowerCase(Locale.ROOT);
        if (!current.email().equals(email) && accountRepository.existsByEmail(email))
        {
            throw new DuplicateAccountException();
        }

        Account updated = current.withProfile(email, command.displayName().trim(), command.role(), Instant.now());
        Account saved = accountRepository.save(updated);
        userChangedOutbox.enqueue(saved, command.correlationId());
        return AccountView.from(saved);
    }

}
