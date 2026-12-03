package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.application.dto.WorkOrderSearch;
import com.shubham.forgeops.maintenance.application.dto.PageSpec;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.WorkOrderJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class WorkOrderPersistenceAdapter implements MaintenanceRepositoryPort
{
    private final WorkOrderJpaRepository repository;
    private final EntityManager entityManager;
    public WorkOrderPersistenceAdapter(WorkOrderJpaRepository repository, EntityManager entityManager)
    {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override @Transactional
    public long nextWorkOrderNumber()
    {
        return ((Number) entityManager.createNativeQuery("select nextval('work_order_id_seq')").getSingleResult()).longValue();
    }
    @Override
    public WorkOrder save(WorkOrder workOrder)
    {
        return toDomain(repository.save(toEntity(workOrder)));
    }
    @Override
    public Optional<WorkOrder> findById(UUID id)
    {
        return repository.findById(id).map(WorkOrderPersistenceAdapter::toDomain);
    }
    @Override
    public PageResult<WorkOrder> search(WorkOrderSearch search)
    {
        String query = search.query() == null || search.query().isBlank() ? null : "%" + search.query().trim().toLowerCase() + "%";
        PageRequest pageRequest = pageRequest(search.page());
        Page<WorkOrder> result = repository.search(search.status(), search.technicianId(), query, pageRequest)
                .map(WorkOrderPersistenceAdapter::toDomain);
        return pageResult(result);
    }
    @Override
    public PageResult<WorkOrder> completedForAsset(UUID assetId, PageSpec page)
    {
        return pageResult(repository.findByAssetIdAndStatusOrderByCompletedAtDesc(assetId,
                WorkOrderStatus.COMPLETED, pageRequest(page)).map(WorkOrderPersistenceAdapter::toDomain));
    }
    @Override
    public Map<WorkOrderStatus, Long> countsByStatus()
    {
        Map<WorkOrderStatus, Long> counts = new EnumMap<>(WorkOrderStatus.class);
        repository.countsByStatus().forEach(row -> counts.put((WorkOrderStatus) row[0], (Long) row[1]));
        return counts;
    }
    @Override
    public long countCompletedAfter(Instant since)
    {
        return repository.countByStatusAndCompletedAtAfter(WorkOrderStatus.COMPLETED, since);
    }
    @Override
    public long countUpcomingScheduledAfter(LocalDate from)
    {
        return repository.countUpcoming(from, List.of(WorkOrderStatus.IN_PROGRESS,
                WorkOrderStatus.SUBMITTED_FOR_REVIEW, WorkOrderStatus.COMPLETED, WorkOrderStatus.CANCELLED));
    }
    @Override
    public Map<WorkOrderStatus, Long> countsByTechnician(UUID technicianId)
    {
        Map<WorkOrderStatus, Long> counts = new EnumMap<>(WorkOrderStatus.class);
        repository.countsByTechnician(technicianId).forEach(row -> counts.put((WorkOrderStatus) row[0], (Long) row[1]));
        return counts;
    }
    @Override
    public long countForTechnician(UUID technicianId)
    {
        return repository.countByTechnicianId(technicianId);
    }
    @Override
    public List<WorkOrder> recentCompletedForTechnician(UUID technicianId, int limit)
    {
        int boundedLimit = Math.max(1, Math.min(limit, 20));
        return repository.findByTechnicianIdAndStatusOrderByCompletedAtDesc(technicianId, WorkOrderStatus.COMPLETED,
                PageRequest.of(0, boundedLimit)).map(WorkOrderPersistenceAdapter::toDomain).getContent();
    }
    @Override
    public List<WorkOrder> overdueBefore(LocalDate dateExclusive, UUID technicianId, int limit)
    {
        int boundedLimit = Math.max(1, Math.min(limit, 100));
        return repository.findOverdue(dateExclusive, technicianId,
                        List.of(WorkOrderStatus.COMPLETED, WorkOrderStatus.CANCELLED), PageRequest.of(0, boundedLimit))
                .stream().map(WorkOrderPersistenceAdapter::toDomain).toList();
    }
    @Override
    public long countOverdueBefore(LocalDate dateExclusive, UUID technicianId)
    {
        return repository.countOverdue(dateExclusive, technicianId,
                List.of(WorkOrderStatus.COMPLETED, WorkOrderStatus.CANCELLED));
    }
    private static WorkOrderJpaEntity toEntity(WorkOrder w)
    {
        return new WorkOrderJpaEntity(w.id(), w.workOrderId(), w.assetId(), w.machineId(), w.machineName(), w.type(),
                w.description(), w.priority(), w.technicianId(), w.technicianName(), w.scheduledDate(), w.startedAt(),
                w.completedAt(), w.workPerformed(), w.sparePartsUsed(), w.labourHours(), w.maintenanceCost(),
                w.technicianNotes(), w.managerReviewNotes(), w.status(), w.createdAt(), w.updatedAt());
    }
    private static WorkOrder toDomain(WorkOrderJpaEntity w)
    {
        return new WorkOrder(w.getId(), w.getWorkOrderId(), w.getAssetId(), w.getMachineId(), w.getMachineName(),
                w.getType(), w.getDescription(), w.getPriority(), w.getTechnicianId(), w.getTechnicianName(),
                w.getScheduledDate(), w.getStartedAt(), w.getCompletedAt(), w.getWorkPerformed(), w.getSparePartsUsed(),
                w.getLabourHours(), w.getMaintenanceCost(), w.getTechnicianNotes(), w.getManagerReviewNotes(),
                w.getStatus(), w.getCreatedAt(), w.getUpdatedAt());
    }
    private static PageRequest pageRequest(PageSpec page)
    {
        Sort.Direction direction = page.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page.page(), page.size(), Sort.by(direction, page.sortBy()));
    }
    private static PageResult<WorkOrder> pageResult(Page<WorkOrder> page)
    {
        return new PageResult<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }
}
