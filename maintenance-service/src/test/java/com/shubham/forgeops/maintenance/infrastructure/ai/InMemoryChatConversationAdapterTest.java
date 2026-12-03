package com.shubham.forgeops.maintenance.infrastructure.ai;

import com.shubham.forgeops.maintenance.application.dto.ChatTurn;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryChatConversationAdapterTest
{
    @Test
    void keepsHistoriesSeparateByUserAndClearsOnlyTheRequestedConversation()
    {
        var store = new InMemoryChatConversationAdapter(Clock.systemUTC());
        UUID firstUser = UUID.randomUUID();
        UUID secondUser = UUID.randomUUID();
        UUID conversationId = UUID.randomUUID();
        ChatTurn firstTurn = new ChatTurn("Question one", "Answer one", Clock.systemUTC().instant());

        store.transact(firstUser, conversationId, history -> {
            assertTrue(history.isEmpty());
            return firstTurn;
        });
        store.transact(secondUser, conversationId, history -> {
            assertTrue(history.isEmpty());
            return new ChatTurn("Different user question", "Different user answer", Clock.systemUTC().instant());
        });
        store.clear(firstUser, conversationId);
        store.transact(firstUser, conversationId, history -> {
            assertTrue(history.isEmpty());
            return new ChatTurn("Question after clear", "Fresh answer", Clock.systemUTC().instant());
        });

        store.transact(secondUser, conversationId, history -> {
            assertEquals(1, history.size());
            assertEquals("Different user question", history.getFirst().userMessage());
            return new ChatTurn("Second user's follow-up", "Still isolated", Clock.systemUTC().instant());
        });
        store.transact(firstUser, conversationId, history -> {
            assertEquals(List.of("Question after clear"), history.stream().map(ChatTurn::userMessage).toList());
            return new ChatTurn("First user's follow-up", "Still isolated", Clock.systemUTC().instant());
        });
    }
}
