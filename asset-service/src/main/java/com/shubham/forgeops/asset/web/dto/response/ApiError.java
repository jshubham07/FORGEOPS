package com.shubham.forgeops.asset.web.dto.response;

import java.time.Instant;

public record ApiError(Instant timestamp, int status, String error, String message, String path)
{
}
