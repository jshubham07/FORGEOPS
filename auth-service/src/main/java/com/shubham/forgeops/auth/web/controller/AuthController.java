package com.shubham.forgeops.auth.web.controller;

import com.shubham.forgeops.auth.application.dto.AccountView;
import com.shubham.forgeops.auth.application.dto.CreateAccountCommand;
import com.shubham.forgeops.auth.application.dto.UpdateAccountCommand;
import com.shubham.forgeops.auth.application.port.in.AuthenticateAccountUseCase;
import com.shubham.forgeops.auth.application.port.in.CreateAccountUseCase;
import com.shubham.forgeops.auth.application.port.in.GetAccountByIdUseCase;
import com.shubham.forgeops.auth.application.port.in.GetAdminDashboardUseCase;
import com.shubham.forgeops.auth.application.port.in.GetAllAccountsUseCase;
import com.shubham.forgeops.auth.application.port.in.SetAccountActiveUseCase;
import com.shubham.forgeops.auth.application.port.in.UpdateAccountUseCase;
import com.shubham.forgeops.auth.application.dto.AdminDashboardSummary;
import com.shubham.forgeops.auth.application.dto.LoginResult;
import com.shubham.forgeops.auth.application.port.in.RequestPasswordRecoveryUseCase;
import com.shubham.forgeops.auth.application.port.in.VerifyPasswordRecoveryOtpUseCase;
import com.shubham.forgeops.auth.application.port.in.ResetPasswordUseCase;
import com.shubham.forgeops.auth.web.dto.request.CreateAccountRequest;
import com.shubham.forgeops.auth.web.dto.request.LoginRequest;
import com.shubham.forgeops.auth.web.dto.request.PasswordRecoveryRequest;
import com.shubham.forgeops.auth.web.dto.request.VerifyRecoveryOtpRequest;
import com.shubham.forgeops.auth.web.dto.request.ResetPasswordRequest;
import com.shubham.forgeops.auth.web.dto.request.SetAccountActiveRequest;
import com.shubham.forgeops.auth.web.dto.request.UpdateAccountRequest;
import com.shubham.forgeops.auth.web.dto.response.CsrfResponse;
import com.shubham.forgeops.auth.web.dto.response.LoginResponse;
import com.shubham.forgeops.auth.web.dto.response.PasswordRecoveryResponse;
import com.shubham.forgeops.auth.web.dto.response.OtpVerificationResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController
{

    private final AuthenticateAccountUseCase authenticateAccount;
    private final CreateAccountUseCase createAccount;
    private final UpdateAccountUseCase updateAccount;
    private final SetAccountActiveUseCase setAccountActive;
    private final GetAccountByIdUseCase getAccountById;
    private final GetAllAccountsUseCase getAllAccounts;
    private final GetAdminDashboardUseCase getAdminDashboard;
    private final RequestPasswordRecoveryUseCase requestPasswordRecovery;
    private final VerifyPasswordRecoveryOtpUseCase verifyPasswordRecoveryOtp;
    private final ResetPasswordUseCase resetPassword;
    private final String cookieName;
    private final boolean cookieSecure;

    public AuthController(
            AuthenticateAccountUseCase authenticateAccount,
            CreateAccountUseCase createAccount,
            UpdateAccountUseCase updateAccount,
            SetAccountActiveUseCase setAccountActive,
            GetAccountByIdUseCase getAccountById,
            GetAllAccountsUseCase getAllAccounts,
            GetAdminDashboardUseCase getAdminDashboard,
            RequestPasswordRecoveryUseCase requestPasswordRecovery,
            VerifyPasswordRecoveryOtpUseCase verifyPasswordRecoveryOtp,
            ResetPasswordUseCase resetPassword,
            @Value("${forgeops.security.jwt.cookie-name:FORGEOPS_ACCESS}") String cookieName,
            @Value("${forgeops.security.jwt.cookie-secure:false}") boolean cookieSecure
    )
    {
        this.authenticateAccount = authenticateAccount;
        this.createAccount = createAccount;
        this.updateAccount = updateAccount;
        this.setAccountActive = setAccountActive;
        this.getAccountById = getAccountById;
        this.getAllAccounts = getAllAccounts;
        this.getAdminDashboard = getAdminDashboard;
        this.requestPasswordRecovery = requestPasswordRecovery;
        this.verifyPasswordRecoveryOtp = verifyPasswordRecoveryOtp;
        this.resetPassword = resetPassword;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken csrfToken)
    {
        return new CsrfResponse(csrfToken.getToken(), csrfToken.getHeaderName());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request)
    {
        LoginResult result = authenticateAccount.execute(request.email(), request.password());
        ResponseCookie cookie = ResponseCookie.from(cookieName, result.jwt())
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofSeconds(result.expiresInSeconds()))
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(LoginResponse.from(AccountView.from(result.account()), result.expiresInSeconds()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout()
    {
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie.toString()).build();
    }

    @PostMapping("/password/recovery")
    public ResponseEntity<PasswordRecoveryResponse> requestPasswordRecovery(
            @Valid @RequestBody PasswordRecoveryRequest request
    )
    {
        requestPasswordRecovery.execute(request.email());
        return ResponseEntity.accepted().body(new PasswordRecoveryResponse(
                "If the account can receive recovery email, a code will arrive shortly."
        ));
    }

    @PostMapping("/password/verify-otp")
    public OtpVerificationResponse verifyRecoveryOtp(@Valid @RequestBody VerifyRecoveryOtpRequest request)
    {
        var result = verifyPasswordRecoveryOtp.execute(request.email(), request.otp());
        return new OtpVerificationResponse(result.verified(), result.resetToken());
    }

    @PostMapping("/password/reset")
    public ResponseEntity<Void> resetAccountPassword(@Valid @RequestBody ResetPasswordRequest request)
    {
        boolean changed = resetPassword.execute(request.email(), request.resetToken(), request.newPassword());
        if (!changed)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password recovery verification is invalid or expired.");
        }
        ResponseCookie expiredCookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, expiredCookie.toString()).build();
    }

    @GetMapping("/me")
    public AccountView currentAccount(@AuthenticationPrincipal Jwt jwt)
    {
        return getAccountById.execute(UUID.fromString(jwt.getSubject()));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AccountView> users()
    {
        return getAllAccounts.execute();
    }

    @GetMapping("/users/{accountId}")
    @PreAuthorize("hasRole('ADMIN')")
    public AccountView user(@PathVariable UUID accountId)
    {
        return getAccountById.execute(accountId);
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AccountView> createUser(
            @Valid @RequestBody CreateAccountRequest request,
            @RequestHeader(name = "X-Correlation-ID", required = false) String correlationId
    )
    {
        if (request.role().name().equals("ADMIN"))
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admin accounts require the one-time bootstrap.");
        }
        AccountView account = createAccount.execute(new CreateAccountCommand(
                request.email(),
                request.password(),
                request.displayName(),
                request.role(),
                normalizeCorrelationId(correlationId)
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    @PutMapping("/users/{accountId}")
    @PreAuthorize("hasRole('ADMIN')")
    public AccountView updateUser(
            @PathVariable UUID accountId,
            @Valid @RequestBody UpdateAccountRequest request,
            @RequestHeader(name = "X-Correlation-ID", required = false) String correlationId
    )
    {
        return updateAccount.execute(new UpdateAccountCommand(
                accountId,
                request.email(),
                request.displayName(),
                request.role(),
                normalizeCorrelationId(correlationId)
        ));
    }

    @PatchMapping("/users/{accountId}/active")
    @PreAuthorize("hasRole('ADMIN')")
    public AccountView setUserActive(
            @PathVariable UUID accountId,
            @Valid @RequestBody SetAccountActiveRequest request,
            @RequestHeader(name = "X-Correlation-ID", required = false) String correlationId
    )
    {
        return setAccountActive.execute(accountId, request.active(), normalizeCorrelationId(correlationId));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminDashboardSummary adminDashboard()
    {
        return getAdminDashboard.execute();
    }

    private String normalizeCorrelationId(String correlationId)
    {
        if (correlationId == null || correlationId.isBlank() || correlationId.length() > 100)
        {
            return UUID.randomUUID().toString();
        }
        return correlationId;
    }

}
