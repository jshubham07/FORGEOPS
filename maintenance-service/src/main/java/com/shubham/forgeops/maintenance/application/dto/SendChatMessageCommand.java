package com.shubham.forgeops.maintenance.application.dto;

import java.util.UUID;

public record SendChatMessageCommand(UUID userId, ChatRole role, UUID conversationId, String message)
{
}
