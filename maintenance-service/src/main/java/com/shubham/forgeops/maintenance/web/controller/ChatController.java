package com.shubham.forgeops.maintenance.web.controller;

import com.shubham.forgeops.maintenance.application.dto.ChatRole;
import com.shubham.forgeops.maintenance.application.dto.SendChatMessageCommand;
import com.shubham.forgeops.maintenance.application.port.in.ClearChatConversationUseCase;
import com.shubham.forgeops.maintenance.application.port.in.SendChatMessageUseCase;
import com.shubham.forgeops.maintenance.web.dto.request.ChatMessageRequest;
import com.shubham.forgeops.maintenance.web.dto.response.ChatMessageResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
public class ChatController
{
    private final SendChatMessageUseCase sendMessage;
    private final ClearChatConversationUseCase clearConversation;

    public ChatController(SendChatMessageUseCase sendMessage, ClearChatConversationUseCase clearConversation)
    {
        this.sendMessage = sendMessage;
        this.clearConversation = clearConversation;
    }

    @PostMapping("/message")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public ChatMessageResponse message(@Valid @RequestBody ChatMessageRequest request,
                                       @AuthenticationPrincipal Jwt jwt)
    {
        var command = new SendChatMessageCommand(userId(jwt), role(jwt), request.conversationId(), request.message());
        var result = sendMessage.execute(command);
        return new ChatMessageResponse(result.conversationId(), result.reply(), result.timestamp());
    }

    @DeleteMapping("/conversation/{conversationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public void clear(@PathVariable UUID conversationId, @AuthenticationPrincipal Jwt jwt)
    {
        clearConversation.execute(userId(jwt), conversationId);
    }

    private static UUID userId(Jwt jwt)
    {
        return UUID.fromString(jwt.getSubject());
    }

    private static ChatRole role(Jwt jwt)
    {
        String claim = jwt.getClaimAsString("role");
        try
        {
            return ChatRole.valueOf(claim);
        }
        catch (RuntimeException exception)
        {
            throw new AccessDeniedException("The authenticated account does not have a supported FORGEOPS role.");
        }
    }
}
