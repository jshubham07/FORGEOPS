package com.shubham.forgeops.maintenance.application.port.out;

import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import java.util.List;
import java.util.UUID;

public interface MaintenanceHistoryPort
{
    void append(WorkOrderActivity activity);
    List<WorkOrderActivity> history(UUID workOrderId);
    List<WorkOrderActivity> recentActivities();
}
