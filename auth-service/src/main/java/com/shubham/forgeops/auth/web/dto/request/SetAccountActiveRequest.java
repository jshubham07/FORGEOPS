package com.shubham.forgeops.auth.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record SetAccountActiveRequest(@NotNull Boolean active)
{

}
