package com.shubham.forgeops.maintenance.web.dto.response;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderActivity;
import java.time.Instant;
import java.util.UUID;
public record HistoryResponse(UUID id, UUID workOrderId, UUID actorId, String actorName,
                              String action, String note, Instant occurredAt)
{
    public static HistoryResponse from(WorkOrderActivity item)
    {
        return new HistoryResponse(item.id(), item.workOrderId(), item.actorId(), item.actorName(), item.action(), item.note(), item.occurredAt());
    }
}

