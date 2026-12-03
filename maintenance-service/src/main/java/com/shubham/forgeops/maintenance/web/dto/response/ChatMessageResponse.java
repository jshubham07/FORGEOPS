package com.shubham.forgeops.maintenance.web.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResponse(UUID conversationId, String reply, Instant timestamp)
{
}
