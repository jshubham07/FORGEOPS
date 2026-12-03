package com.shubham.forgeops.maintenance.application.port.out;

import com.shubham.forgeops.maintenance.domain.model.WorkOrder;

public interface MaintenanceOutboxPort
{
    void enqueueStarted(WorkOrder workOrder, String correlationId);
    void enqueueCompleted(WorkOrder workOrder, String correlationId);
}
