package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.application.dto.TechnicianDashboardSummary;
import java.util.UUID;

public interface GetTechnicianDashboardUseCase
{
    TechnicianDashboardSummary execute(UUID technicianId);
}
