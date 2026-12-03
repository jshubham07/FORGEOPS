package com.shubham.forgeops.maintenance.infrastructure.ai;

import com.shubham.forgeops.maintenance.application.exception.ChatProviderUnavailableException;
import com.shubham.forgeops.maintenance.application.port.out.ChatModelPort;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SpringAiChatModelAdapter implements ChatModelPort
{
    private final ObjectProvider<ChatClient.Builder> builders;
    private final boolean enabled;

    public SpringAiChatModelAdapter(ObjectProvider<ChatClient.Builder> builders,
                                    @Value("${forgeops.ai.enabled:true}") boolean enabled)
    {
        this.builders = builders;
        this.enabled = enabled;
    }

    @Override
    public String generate(String systemPrompt, String userMessage)
    {
        if (!enabled)
        {
            throw new ChatProviderUnavailableException("The AI provider is disabled.");
        }
        ChatClient.Builder builder = builders.getIfAvailable();
        if (builder == null)
        {
            throw new ChatProviderUnavailableException("No AI chat model is configured.");
        }

        return builder.build().prompt()
                .system(systemPrompt)
                .user(userMessage)
                .call()
                .content();
    }
}
