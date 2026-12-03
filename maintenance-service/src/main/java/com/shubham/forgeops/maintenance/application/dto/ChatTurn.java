package com.shubham.forgeops.maintenance.application.dto;

import java.time.Instant;

public record ChatTurn(String userMessage, String assistantMessage, Instant createdAt)
{
}
