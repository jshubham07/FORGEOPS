package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.dto.CreateAccountCommand;
import com.shubham.forgeops.auth.application.port.in.CreateAccountUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.PasswordHasherPort;
import com.shubham.forgeops.auth.application.port.out.UserChangedOutboxPort;
import com.shubham.forgeops.auth.domain.enums.Role;
import com.shubham.forgeops.auth.domain.exception.DuplicateAccountException;
import com.shubham.forgeops.auth.domain.model.Account;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class CreateAccountUseCaseImpl implements CreateAccountUseCase
{

    private final AccountRepositoryPort accountRepository;
    private final PasswordHasherPort passwordHasher;
    private final UserChangedOutboxPort userChangedOutbox;

    public CreateAccountUseCaseImpl(
            AccountRepositoryPort accountRepository,
            PasswordHasherPort passwordHasher,
            UserChangedOutboxPort userChangedOutbox
    )
    {
        this.accountRepository = accountRepository;
        this.passwordHasher = passwordHasher;
        this.userChangedOutbox = userChangedOutbox;
    }

    @Override
    @Transactional
    public AccountView execute(CreateAccountCommand command)
    {
        if (command.role() == Role.ADMIN)
        {
            throw new IllegalArgumentException("Admin accounts can only be created through the one-time bootstrap.");
        }

        String email = normalizeEmail(command.email());
        if (accountRepository.existsByEmail(email))
        {
            throw new DuplicateAccountException();
        }

        Instant now = Instant.now();
        Account account = new Account(
                UUID.randomUUID(),
                email,
                passwordHasher.hash(command.rawPassword()),
                command.displayName().trim(),
                command.role(),
                true,
                now,
                now
        );

        Account saved = accountRepository.save(account);
        userChangedOutbox.enqueue(saved, command.correlationId());
        return AccountView.from(saved);
    }

    private String normalizeEmail(String email)
    {
        return email.trim().toLowerCase(Locale.ROOT);
    }

}
