package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.application.dto.ChatMessageResult;
import com.shubham.forgeops.maintenance.application.dto.SendChatMessageCommand;

public interface SendChatMessageUseCase
{
    ChatMessageResult execute(SendChatMessageCommand command);
}
