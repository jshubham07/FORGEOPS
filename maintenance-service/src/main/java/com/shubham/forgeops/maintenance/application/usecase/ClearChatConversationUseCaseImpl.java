package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.ClearChatConversationUseCase;
import com.shubham.forgeops.maintenance.application.port.out.ChatConversationPort;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class ClearChatConversationUseCaseImpl implements ClearChatConversationUseCase
{
    private final ChatConversationPort conversations;

    public ClearChatConversationUseCaseImpl(ChatConversationPort conversations)
    {
        this.conversations = conversations;
    }

    @Override
    public void execute(UUID userId, UUID conversationId)
    {
        conversations.clear(userId, conversationId);
    }
}
