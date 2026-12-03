package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.application.dto.WorkSubmissionCommand;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import java.util.UUID;

public interface SubmitWorkOrderUseCase
{
    WorkOrder execute(UUID workOrderId, WorkSubmissionCommand command);
}
