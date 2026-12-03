package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.AdminDashboardSummary;
import com.shubham.forgeops.auth.application.port.in.GetAdminDashboardUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.domain.enums.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetAdminDashboardUseCaseImpl implements GetAdminDashboardUseCase
{

    private final AccountRepositoryPort accountRepository;

    public GetAdminDashboardUseCaseImpl(AccountRepositoryPort accountRepository)
    {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardSummary execute()
    {
        return new AdminDashboardSummary(
                accountRepository.countAll(),
                accountRepository.countByRole(Role.MAINTENANCE_MANAGER),
                accountRepository.countByRole(Role.TECHNICIAN),
                accountRepository.countInactive()
        );
    }

}
