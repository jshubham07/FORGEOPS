package com.shubham.forgeops.maintenance.web.exception;

import com.shubham.forgeops.maintenance.application.exception.ChatContextUnavailableException;
import com.shubham.forgeops.maintenance.application.exception.ChatProviderUnavailableException;
import com.shubham.forgeops.maintenance.web.controller.ChatController;
import com.shubham.forgeops.maintenance.web.dto.response.ChatErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ChatController.class)
public class ChatExceptionHandler
{
    @ExceptionHandler(ChatProviderUnavailableException.class)
    public ResponseEntity<ChatErrorResponse> providerUnavailable(ChatProviderUnavailableException exception)
    {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ChatErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(ChatContextUnavailableException.class)
    public ResponseEntity<ChatErrorResponse> contextUnavailable(ChatContextUnavailableException exception)
    {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ChatErrorResponse(exception.getMessage()));
    }
}
