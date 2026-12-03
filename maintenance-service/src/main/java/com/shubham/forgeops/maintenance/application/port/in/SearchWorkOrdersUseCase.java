package com.shubham.forgeops.maintenance.application.port.in;

import com.shubham.forgeops.maintenance.application.dto.WorkOrderSearch;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;

public interface SearchWorkOrdersUseCase
{
    PageResult<WorkOrder> execute(WorkOrderSearch search);
}
