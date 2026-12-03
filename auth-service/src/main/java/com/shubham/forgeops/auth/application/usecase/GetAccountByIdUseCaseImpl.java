package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.port.in.GetAccountByIdUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.domain.exception.AccountNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GetAccountByIdUseCaseImpl implements GetAccountByIdUseCase
{

    private final AccountRepositoryPort accountRepository;

    public GetAccountByIdUseCaseImpl(AccountRepositoryPort accountRepository)
    {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountView execute(UUID accountId)
    {
        return accountRepository.findById(accountId)
                .map(AccountView::from)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

}
