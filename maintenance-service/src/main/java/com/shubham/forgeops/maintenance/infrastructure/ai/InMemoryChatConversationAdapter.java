package com.shubham.forgeops.maintenance.infrastructure.ai;

import com.shubham.forgeops.maintenance.application.dto.ChatTurn;
import com.shubham.forgeops.maintenance.application.port.out.ChatConversationPort;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Component
public class InMemoryChatConversationAdapter implements ChatConversationPort
{
    private static final int MAX_TURNS = 8;
    private static final int MAX_CONVERSATIONS = 500;
    private static final Duration CONVERSATION_TTL = Duration.ofHours(2);

    private final ConcurrentHashMap<ConversationKey, Conversation> conversations = new ConcurrentHashMap<>();
    private final Clock clock;

    public InMemoryChatConversationAdapter(Clock clock)
    {
        this.clock = clock;
    }

    @Override
    public ChatTurn transact(UUID userId, UUID conversationId, Function<List<ChatTurn>, ChatTurn> turnGenerator)
    {
        purgeExpired();
        ConversationKey key = new ConversationKey(userId, conversationId);
        Conversation conversation = conversations.computeIfAbsent(key, ignored -> new Conversation(clock.instant()));
        synchronized (conversation)
        {
            List<ChatTurn> previousTurns = new ArrayList<>(conversation.turns);
            ChatTurn turn = turnGenerator.apply(List.copyOf(previousTurns));
            conversation.turns.addLast(turn);
            while (conversation.turns.size() > MAX_TURNS)
            {
                conversation.turns.removeFirst();
            }
            conversation.lastTouched = clock.instant();
            return turn;
        }
    }

    @Override
    public void clear(UUID userId, UUID conversationId)
    {
        Conversation conversation = conversations.get(new ConversationKey(userId, conversationId));
        if (conversation == null)
        {
            return;
        }
        synchronized (conversation)
        {
            conversation.turns.clear();
            conversation.lastTouched = clock.instant();
        }
    }

    private void purgeExpired()
    {
        Instant now = clock.instant();
        Instant expiry = now.minus(CONVERSATION_TTL);
        conversations.entrySet().removeIf(entry -> entry.getValue().lastTouched.isBefore(expiry));
        int overflow = conversations.size() - MAX_CONVERSATIONS;
        if (overflow > 0)
        {
            conversations.entrySet().stream()
                    .sorted(Comparator.comparing(entry -> entry.getValue().lastTouched))
                    .limit(overflow)
                    .map(java.util.Map.Entry::getKey)
                    .forEach(conversations::remove);
        }
    }

    private record ConversationKey(UUID userId, UUID conversationId)
    {
    }

    private static final class Conversation
    {
        private final Deque<ChatTurn> turns = new ArrayDeque<>();
        private volatile Instant lastTouched;

        private Conversation(Instant lastTouched)
        {
            this.lastTouched = lastTouched;
        }
    }
}
