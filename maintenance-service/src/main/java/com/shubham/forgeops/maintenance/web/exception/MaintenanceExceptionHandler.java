package com.shubham.forgeops.maintenance.web.exception;
import com.shubham.forgeops.maintenance.domain.exception.WorkOrderNotFoundException;
import com.shubham.forgeops.maintenance.web.dto.response.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import java.time.Instant;
@RestControllerAdvice
public class MaintenanceExceptionHandler
{
    @ExceptionHandler(WorkOrderNotFoundException.class)
    public ResponseEntity<ApiError> notFound(WorkOrderNotFoundException exception, HttpServletRequest request)
    {
        return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(AccessDeniedException exception, HttpServletRequest request)
    {
        return error(HttpStatus.FORBIDDEN, "You do not have access to this maintenance record.", request);
    }
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> invalidTransition(IllegalStateException exception, HttpServletRequest request)
    {
        return error(HttpStatus.CONFLICT, exception.getMessage(), request);
    }
    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ApiError> invalidRequest(Exception exception, HttpServletRequest request)
    {
        boolean invalid = exception instanceof MethodArgumentNotValidException || exception instanceof HandlerMethodValidationException;
        return error(HttpStatus.BAD_REQUEST, invalid ? "Request validation failed." : exception.getMessage(), request);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> conflict(DataIntegrityViolationException exception, HttpServletRequest request)
    {
        return error(HttpStatus.CONFLICT, "The operation conflicts with an existing record.", request);
    }
    private ResponseEntity<ApiError> error(HttpStatus status, String message, HttpServletRequest request)
    {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, request.getRequestURI()));
    }
}

