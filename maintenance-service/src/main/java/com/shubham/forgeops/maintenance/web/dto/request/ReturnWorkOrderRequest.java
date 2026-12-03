package com.shubham.forgeops.maintenance.web.dto.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ReturnWorkOrderRequest(@NotBlank @Size(max = 3000) String explanation)
{
}
