package com.shubham.forgeops.maintenance.application.port.in;

import java.util.UUID;

public interface ClearChatConversationUseCase
{
    void execute(UUID userId, UUID conversationId);
}
