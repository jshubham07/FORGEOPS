package com.shubham.forgeops.asset.application.port.out;

import java.time.Instant;
import java.util.UUID;

public interface ProcessedEventPort
{
    boolean contains(UUID eventId);
    void record(UUID eventId, Instant processedAt);
}
