package com.shubham.forgeops.maintenance.application;

import com.shubham.forgeops.maintenance.application.dto.ChatRole;
import com.shubham.forgeops.maintenance.application.dto.SendChatMessageCommand;
import com.shubham.forgeops.maintenance.application.exception.ChatContextUnavailableException;
import com.shubham.forgeops.maintenance.application.exception.ChatProviderUnavailableException;
import com.shubham.forgeops.maintenance.application.port.out.ChatModelPort;
import com.shubham.forgeops.maintenance.application.port.out.ForgeOpsChatContextPort;
import com.shubham.forgeops.maintenance.application.usecase.SendChatMessageUseCaseImpl;
import com.shubham.forgeops.maintenance.infrastructure.ai.InMemoryChatConversationAdapter;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SendChatMessageUseCaseTest
{
    @Test
    void sendsLiveContextAndRecentTurnsToTheLanguageModel()
    {
        UUID userId = UUID.randomUUID();
        UUID conversationId = UUID.randomUUID();
        Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
        AtomicReference<String> latestSystemPrompt = new AtomicReference<>();
        ChatModelPort model = (systemPrompt, message) -> {
            latestSystemPrompt.set(systemPrompt);
            return "Generated answer for: " + message;
        };
        ForgeOpsChatContextPort context = (question, authenticatedUserId, role, history) ->
                "Persisted work-order count: 3; matching order: WO-00003.";
        var useCase = new SendChatMessageUseCaseImpl(
                new InMemoryChatConversationAdapter(clock), model, context, clock);

        var first = useCase.execute(new SendChatMessageCommand(userId, ChatRole.MAINTENANCE_MANAGER,
                conversationId, "Summarize the open work"));
        var second = useCase.execute(new SendChatMessageCommand(userId, ChatRole.MAINTENANCE_MANAGER,
                conversationId, "Which order was that?"));

        assertEquals("Generated answer for: Which order was that?", second.reply());
        assertEquals(conversationId, first.conversationId());
        assertEquals(clock.instant(), second.timestamp());
        assertTrue(latestSystemPrompt.get().contains("Persisted work-order count: 3"));
        assertTrue(latestSystemPrompt.get().contains("Authenticated role: MAINTENANCE_MANAGER"));
        assertTrue(latestSystemPrompt.get().contains("User: Summarize the open work"));
        assertTrue(latestSystemPrompt.get().contains("Assistant: Generated answer for: Summarize the open work"));
    }

    @Test
    void convertsProviderTimeoutsIntoASafeRetryMessage()
    {
        Clock clock = Clock.systemUTC();
        var useCase = new SendChatMessageUseCaseImpl(new InMemoryChatConversationAdapter(clock),
                (systemPrompt, message) -> { throw new IllegalStateException("Provider timed out"); },
                (question, userId, role, history) -> "No business records were requested.", clock);

        ChatProviderUnavailableException exception = assertThrows(ChatProviderUnavailableException.class,
                () -> useCase.execute(new SendChatMessageCommand(UUID.randomUUID(), ChatRole.ADMIN,
                        UUID.randomUUID(), "Hello")));

        assertTrue(exception.getMessage().contains("temporarily unavailable or timed out"));
    }

    @Test
    void reportsUnavailableBusinessContextWithoutSendingAnAnswer()
    {
        Clock clock = Clock.systemUTC();
        var useCase = new SendChatMessageUseCaseImpl(new InMemoryChatConversationAdapter(clock),
                (systemPrompt, message) -> "This must not be called.",
                (question, userId, role, history) -> { throw new IllegalStateException("Database unavailable"); }, clock);

        ChatContextUnavailableException exception = assertThrows(ChatContextUnavailableException.class,
                () -> useCase.execute(new SendChatMessageCommand(UUID.randomUUID(), ChatRole.ADMIN,
                        UUID.randomUUID(), "How many assets?")));

        assertTrue(exception.getMessage().contains("records could not be retrieved"));
    }
}
