package com.shubham.forgeops.maintenance.application.dto;
import java.math.BigDecimal;
import java.util.UUID;
public record WorkSubmissionCommand(UUID technicianId, String technicianName, String workPerformed,
                                    String sparePartsUsed, BigDecimal labourHours, BigDecimal maintenanceCost, String notes)
{
}
