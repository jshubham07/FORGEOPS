package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.dto.WorkOrderSearch;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import com.shubham.forgeops.maintenance.application.port.in.SearchWorkOrdersUseCase;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import org.springframework.stereotype.Service;

@Service
public class SearchWorkOrdersUseCaseImpl implements SearchWorkOrdersUseCase
{
    private final MaintenanceRepositoryPort workOrders;

    public SearchWorkOrdersUseCaseImpl(MaintenanceRepositoryPort workOrders)
    {
        this.workOrders = workOrders;
    }

    @Override
    public PageResult<WorkOrder> execute(WorkOrderSearch search)
    {
        return workOrders.search(search);
    }
}
