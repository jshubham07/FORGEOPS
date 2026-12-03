package com.shubham.forgeops.maintenance.application.port.out;

import com.shubham.forgeops.maintenance.application.dto.ChatTurn;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public interface ChatConversationPort
{
    ChatTurn transact(UUID userId, UUID conversationId, Function<List<ChatTurn>, ChatTurn> turnGenerator);

    void clear(UUID userId, UUID conversationId);
}
