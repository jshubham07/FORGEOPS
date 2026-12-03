package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.WorkOrderActivityJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface WorkOrderActivityJpaRepository extends JpaRepository<WorkOrderActivityJpaEntity, UUID>
{
    List<WorkOrderActivityJpaEntity> findByWorkOrderIdOrderByOccurredAtAsc(UUID workOrderId);
    List<WorkOrderActivityJpaEntity> findTop10ByOrderByOccurredAtDesc();
}
