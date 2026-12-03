package com.shubham.forgeops.maintenance.application.dto;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResult(UUID conversationId, String reply, Instant timestamp)
{
}
