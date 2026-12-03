package com.shubham.forgeops.maintenance.application.port.in;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.application.dto.PageSpec;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import java.util.UUID;
public interface GetMachineMaintenanceHistoryUseCase
{
    PageResult<WorkOrder> execute(UUID assetId, PageSpec page);
}
