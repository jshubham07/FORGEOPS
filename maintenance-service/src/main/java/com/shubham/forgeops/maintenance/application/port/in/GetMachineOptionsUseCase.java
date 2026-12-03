package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import java.util.List;

public interface GetMachineOptionsUseCase
{
    List<MachineReference> execute();
}
