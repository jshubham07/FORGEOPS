package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.port.in.BootstrapAdminUseCase;
import com.shubham.forgeops.auth.application.port.out.AdminBootstrapLockPort;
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
public class BootstrapAdminUseCaseImpl implements BootstrapAdminUseCase
{

    private final AccountRepositoryPort accountRepository;
    private final AdminBootstrapLockPort bootstrapLock;
    private final PasswordHasherPort passwordHasher;
    private final UserChangedOutboxPort userChangedOutbox;

    public BootstrapAdminUseCaseImpl(
            AccountRepositoryPort accountRepository,
            AdminBootstrapLockPort bootstrapLock,
            PasswordHasherPort passwordHasher,
            UserChangedOutboxPort userChangedOutbox
    )
    {
        this.accountRepository = accountRepository;
        this.bootstrapLock = bootstrapLock;
        this.passwordHasher = passwordHasher;
        this.userChangedOutbox = userChangedOutbox;
    }

    @Override
    @Transactional
    public boolean execute(String email, String password, String displayName)
    {
        bootstrapLock.acquireExclusiveLock();
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        long existingAdmins = accountRepository.countByRole(Role.ADMIN);
        if (existingAdmins > 0)
        {
            Account configuredAdmin = accountRepository.findByEmail(normalizedEmail).orElse(null);
            if (configuredAdmin != null && configuredAdmin.role() == Role.ADMIN)
            {
                if (passwordHasher.matches(password, configuredAdmin.passwordHash()))
                {
                    return false;
                }
                Account updated = configuredAdmin.withPasswordHash(
                        passwordHasher.hash(password),
                        Instant.now()
                );
                accountRepository.save(updated);
                return true;
            }

            if (configuredAdmin != null)
            {
                throw new DuplicateAccountException();
            }

            if (existingAdmins == 1)
            {
                Account existingAdmin = accountRepository.findAll().stream()
                        .filter(account -> account.role() == Role.ADMIN)
                        .findFirst()
                        .orElse(null);
                if (existingAdmin == null)
                {
                    return false;
                }

                Account synchronizedAdmin = existingAdmin.withProfile(
                        normalizedEmail,
                        existingAdmin.displayName(),
                        existingAdmin.role(),
                        Instant.now()
                );
                if (!passwordHasher.matches(password, existingAdmin.passwordHash()))
                {
                    synchronizedAdmin = synchronizedAdmin.withPasswordHash(
                            passwordHasher.hash(password),
                            Instant.now()
                    );
                }
                Account saved = accountRepository.save(synchronizedAdmin);
                userChangedOutbox.enqueue(saved, "admin-bootstrap-sync");
                return true;
            }
            return false;
        }

        if (accountRepository.existsByEmail(normalizedEmail))
        {
            throw new DuplicateAccountException();
        }

        Instant now = Instant.now();
        Account admin = new Account(
                UUID.randomUUID(),
                normalizedEmail,
                passwordHasher.hash(password),
                displayName.trim(),
                Role.ADMIN,
                true,
                now,
                now
        );
        Account saved = accountRepository.save(admin);
        userChangedOutbox.enqueue(saved, "admin-bootstrap");
        return true;
    }

}
