package com.shubham.forgeops.auth.infrastructure.security;

import com.shubham.forgeops.auth.application.port.out.AccountRepositoryPort;
import com.shubham.forgeops.auth.application.port.out.TokenIssuerPort;
import com.shubham.forgeops.auth.domain.model.Account;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Locale;

@Component
public class GoogleOidcLoginSuccessHandler implements AuthenticationSuccessHandler
{

    private final AccountRepositoryPort accountRepository;
    private final TokenIssuerPort tokenIssuer;
    private final String uiBaseUrl;
    private final String cookieName;
    private final boolean cookieSecure;

    public GoogleOidcLoginSuccessHandler(
            AccountRepositoryPort accountRepository,
            TokenIssuerPort tokenIssuer,
            @Value("${forgeops.ui.base-url:http://localhost:8080}") String uiBaseUrl,
            @Value("${forgeops.security.jwt.cookie-name:FORGEOPS_ACCESS}") String cookieName,
            @Value("${forgeops.security.jwt.cookie-secure:false}") boolean cookieSecure
    )
    {
        this.accountRepository = accountRepository;
        this.tokenIssuer = tokenIssuer;
        this.uiBaseUrl = uiBaseUrl.replaceAll("/$", "");
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException
    {
        if (!(authentication.getPrincipal() instanceof OidcUser oidcUser))
        {
            redirect(response, "/login?oauthError=google");
            return;
        }

        String email = oidcUser.getClaimAsString("email");
        boolean emailVerified = Boolean.TRUE.equals(oidcUser.getClaimAsBoolean("email_verified"));
        if (email == null || !emailVerified)
        {
            redirect(response, "/login?oauthError=google");
            return;
        }

        Account account = accountRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT))
                .filter(Account::active)
                .orElse(null);
        if (account == null)
        {
            redirect(response, "/login?oauthError=not-provisioned");
            return;
        }

        TokenIssuerPort.IssuedToken token = tokenIssuer.issue(account);
        ResponseCookie cookie = ResponseCookie.from(cookieName, token.value())
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofSeconds(token.expiresInSeconds()))
                .build();
        response.addHeader("Set-Cookie", cookie.toString());

        if (request.getSession(false) != null)
        {
            request.getSession(false).invalidate();
        }

        redirect(response, dashboardFor(account));
    }

    private String dashboardFor(Account account)
    {
        return switch (account.role())
        {
            case ADMIN -> uiBaseUrl + "/admin/dashboard";
            case MAINTENANCE_MANAGER -> uiBaseUrl + "/manager/dashboard";
            case TECHNICIAN -> uiBaseUrl + "/technician/dashboard";
        };
    }

    private void redirect(HttpServletResponse response, String location) throws IOException
    {
        response.sendRedirect(location.startsWith("http") ? location : uiBaseUrl + location);
    }

}
