package com.shubham.forgeops.maintenance.web.dto.request;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
public record SubmitWorkOrderRequest(@NotBlank @Size(max = 8000) String workPerformed,
                                     @Size(max = 5000) String sparePartsUsed,
                                     @DecimalMin("0.0") BigDecimal labourHours,
                                     @DecimalMin("0.0") BigDecimal maintenanceCost,
                                     @Size(max = 3000) String notes)
{
}
