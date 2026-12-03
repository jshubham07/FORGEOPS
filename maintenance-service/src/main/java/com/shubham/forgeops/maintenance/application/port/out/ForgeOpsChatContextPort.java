package com.shubham.forgeops.maintenance.application.port.out;

import com.shubham.forgeops.maintenance.application.dto.ChatRole;
import com.shubham.forgeops.maintenance.application.dto.ChatTurn;
import java.util.List;
import java.util.UUID;

public interface ForgeOpsChatContextPort
{
    String retrieve(String question, UUID userId, ChatRole role, List<ChatTurn> history);
}
