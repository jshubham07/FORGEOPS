package com.shubham.forgeops.auth.application.usecase;

import com.shubham.forgeops.auth.application.dto.LoginResult;
import com.shubham.forgeops.auth.application.port.in.AuthenticateAccountUseCase;
import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.AuthenticationPort;
import com.shubham.forgeops.auth.application.port.out.TokenIssuerPort;
import com.shubham.forgeops.auth.domain.model.Account;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthenticateAccountUseCaseImpl implements AuthenticateAccountUseCase
{

    private final AuthenticationPort authenticationPort;
    private final AccountRepositoryPort accountRepository;
    private final TokenIssuerPort tokenIssuer;

    public AuthenticateAccountUseCaseImpl(
            AuthenticationPort authenticationPort,
            AccountRepositoryPort accountRepository,
            TokenIssuerPort tokenIssuer
    )
    {
        this.authenticationPort = authenticationPort;
        this.accountRepository = accountRepository;
        this.tokenIssuer = tokenIssuer;
    }

    @Override
    public LoginResult execute(String email, String password)
    {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        authenticationPort.authenticate(normalizedEmail, password);
        Account account = accountRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalStateException("Authenticated account was not found."));
        TokenIssuerPort.IssuedToken token = tokenIssuer.issue(account);
        return new LoginResult(account, token.value(), token.expiresInSeconds());
    }

}
