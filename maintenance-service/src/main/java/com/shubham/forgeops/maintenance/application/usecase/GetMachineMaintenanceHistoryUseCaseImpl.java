package com.shubham.forgeops.maintenance.application.usecase;
import com.shubham.forgeops.maintenance.application.port.in.GetMachineMaintenanceHistoryUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.application.dto.PageSpec;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import org.springframework.stereotype.Service;
import java.util.UUID;
@Service
public class GetMachineMaintenanceHistoryUseCaseImpl implements GetMachineMaintenanceHistoryUseCase
{
    private final ReferenceRepositoryPort references;
    private final MaintenanceRepositoryPort workOrders;
    public GetMachineMaintenanceHistoryUseCaseImpl(ReferenceRepositoryPort references, MaintenanceRepositoryPort workOrders)
    {
        this.references = references;
        this.workOrders = workOrders;
    }
    @Override
    public PageResult<com.shubham.forgeops.maintenance.domain.model.WorkOrder> execute(UUID assetId, PageSpec page)
    {
        if (references.findMachine(assetId).isEmpty()) throw new IllegalArgumentException("Machine is not available in the local asset directory yet.");
        return workOrders.completedForAsset(assetId, page);
    }
}

