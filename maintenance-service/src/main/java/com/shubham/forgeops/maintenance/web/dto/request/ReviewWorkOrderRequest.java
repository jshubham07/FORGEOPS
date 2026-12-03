package com.shubham.forgeops.maintenance.web.dto.request;
import jakarta.validation.constraints.Size;
public record ReviewWorkOrderRequest(@Size(max = 3000) String notes)
{
}
