package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.TechnicianReference;
import java.util.List;

public interface GetTechnicianOptionsUseCase
{
    List<TechnicianReference> execute();
}
