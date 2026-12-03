package com.shubham.forgeops.auth.web.exception;

import com.shubham.forgeops.auth.domain.exception.AccountNotFoundException;
import com.shubham.forgeops.auth.domain.exception.DuplicateAccountException;
import com.shubham.forgeops.auth.domain.exception.PasswordRecoveryDeliveryException;
import com.shubham.forgeops.auth.domain.exception.PasswordRecoveryNotConfiguredException;
import com.shubham.forgeops.auth.web.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class AuthExceptionHandler
{

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthExceptionHandler.class);

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponse> accountNotFound(AccountNotFoundException exception, HttpServletRequest request)
    {
        return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(DuplicateAccountException.class)
    public ResponseEntity<ErrorResponse> duplicateAccount(DuplicateAccountException exception, HttpServletRequest request)
    {
        return error(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> invalidRequest(Exception exception, HttpServletRequest request)
    {
        return error(HttpStatus.BAD_REQUEST, "The request is invalid.", request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> authenticationFailed(AuthenticationException exception, HttpServletRequest request)
    {
        return error(HttpStatus.UNAUTHORIZED, "Invalid email or password.", request);
    }

    @ExceptionHandler(InternalAuthenticationServiceException.class)
    public ResponseEntity<ErrorResponse> authenticationServiceUnavailable(
            InternalAuthenticationServiceException exception,
            HttpServletRequest request
    )
    {
        Throwable cause = exception.getCause();
        String causeType = cause == null ? "unknown" : cause.getClass().getSimpleName();
        LOGGER.error("Authentication provider could not load account data; causeType={}", causeType);
        return error(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Sign-in is temporarily unavailable. Please try again later.",
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> integrityConflict(DataIntegrityViolationException exception, HttpServletRequest request)
    {
        return error(HttpStatus.CONFLICT, "The requested account change conflicts with existing data.", request);
    }

    @ExceptionHandler(PasswordRecoveryNotConfiguredException.class)
    public ResponseEntity<ErrorResponse> recoveryUnavailable(
            PasswordRecoveryNotConfiguredException exception,
            HttpServletRequest request
    )
    {
        LOGGER.warn("Password recovery is unavailable; missingConfiguration={}", exception.missingConfiguration());
        return error(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Password recovery is temporarily unavailable. Please try again later.",
                request
        );
    }

    @ExceptionHandler(PasswordRecoveryDeliveryException.class)
    public ResponseEntity<ErrorResponse> recoveryDeliveryFailed(
            PasswordRecoveryDeliveryException exception,
            HttpServletRequest request
    )
    {
        Throwable cause = exception.getCause();
        String causeType = cause == null ? "unknown" : cause.getClass().getSimpleName();
        LOGGER.error("Password recovery email delivery failed; causeType={}", causeType);
        return error(
                HttpStatus.SERVICE_UNAVAILABLE,
                "We could not send a recovery code right now. Please try again later.",
                request
        );
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest request)
    {
        return ResponseEntity.status(status).body(new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        ));
    }

}
