package com.shubham.forgeops.auth.web;

import com.shubham.forgeops.auth.domain.exception.PasswordRecoveryNotConfiguredException;
import com.shubham.forgeops.auth.domain.exception.PasswordRecoveryDeliveryException;
import com.shubham.forgeops.auth.web.exception.AuthExceptionHandler;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AuthExceptionHandlerTest
{

    private final AuthExceptionHandler handler = new AuthExceptionHandler();
    private final HttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");

    @Test
    void invalidCredentialsRemainUnauthorized()
    {
        var response = handler.authenticationFailed(new BadCredentialsException("invalid"), request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password.", response.getBody().message());
    }

    @Test
    void accountLoadingFailuresAreUnavailableWithoutLeakingCause()
    {
        var response = handler.authenticationServiceUnavailable(
                new InternalAuthenticationServiceException(
                        "internal failure",
                        new IllegalStateException("sensitive detail")
                ),
                request
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertFalse(response.getBody().message().contains("sensitive detail"));
    }

    @Test
    void recoveryConfigurationFailuresUseUserSafeMessage()
    {
        var response = handler.recoveryUnavailable(
                new PasswordRecoveryNotConfiguredException("SMTP_PASSWORD"),
                request
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertFalse(response.getBody().message().contains("SMTP_PASSWORD"));
    }

    @Test
    void smtpFailuresUseUserSafeMessage()
    {
        var response = handler.recoveryDeliveryFailed(
                new PasswordRecoveryDeliveryException(new IllegalStateException("sensitive mail detail")),
                request
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertFalse(response.getBody().message().contains("sensitive mail detail"));
    }

}
