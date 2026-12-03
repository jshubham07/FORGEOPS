package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.port.in.GetAllAccountsUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetAllAccountsUseCaseImpl implements GetAllAccountsUseCase
{

    private final AccountRepositoryPort accountRepository;

    public GetAllAccountsUseCaseImpl(AccountRepositoryPort accountRepository)
    {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountView> execute()
    {
        return accountRepository.findAll().stream().map(AccountView::from).toList();
    }

}
