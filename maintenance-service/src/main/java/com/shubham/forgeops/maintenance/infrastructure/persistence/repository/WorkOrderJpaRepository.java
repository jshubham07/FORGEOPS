package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.WorkOrderJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Collection;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface WorkOrderJpaRepository extends JpaRepository<WorkOrderJpaEntity, UUID>
{
    @Query("""
            select w from WorkOrderJpaEntity w
            where (:status is null or w.status = :status)
              and (:technicianId is null or w.technicianId = :technicianId)
              and (:query is null or lower(w.workOrderId) like :query or lower(w.machineId) like :query
                   or lower(w.machineName) like :query)
            """)
    Page<WorkOrderJpaEntity> search(@Param("status") WorkOrderStatus status,
                                    @Param("technicianId") UUID technicianId,
                                    @Param("query") String query, Pageable pageable);

    @Query("select w.status, count(w) from WorkOrderJpaEntity w group by w.status")
    List<Object[]> countsByStatus();

    long countByStatusAndCompletedAtAfter(WorkOrderStatus status, Instant since);
    Page<WorkOrderJpaEntity> findByAssetIdAndStatusOrderByCompletedAtDesc(UUID assetId, WorkOrderStatus status, Pageable pageable);

    @Query("select count(w) from WorkOrderJpaEntity w where w.scheduledDate >= :from and w.status not in :excluded")
    long countUpcoming(@Param("from") LocalDate from, @Param("excluded") Collection<WorkOrderStatus> excluded);

    @Query("select w.status, count(w) from WorkOrderJpaEntity w where w.technicianId = :technicianId group by w.status")
    List<Object[]> countsByTechnician(@Param("technicianId") UUID technicianId);

    long countByTechnicianId(UUID technicianId);

    Page<WorkOrderJpaEntity> findByTechnicianIdAndStatusOrderByCompletedAtDesc(
            UUID technicianId, WorkOrderStatus status, Pageable pageable);

    @Query("""
            select w from WorkOrderJpaEntity w
            where w.scheduledDate < :dateExclusive
              and w.status not in :excluded
              and (:technicianId is null or w.technicianId = :technicianId)
            order by w.scheduledDate asc
            """)
    List<WorkOrderJpaEntity> findOverdue(@Param("dateExclusive") LocalDate dateExclusive,
                                         @Param("technicianId") UUID technicianId,
                                         @Param("excluded") Collection<WorkOrderStatus> excluded,
                                         Pageable pageable);

    @Query("""
            select count(w) from WorkOrderJpaEntity w
            where w.scheduledDate < :dateExclusive
              and w.status not in :excluded
              and (:technicianId is null or w.technicianId = :technicianId)
            """)
    long countOverdue(@Param("dateExclusive") LocalDate dateExclusive,
                      @Param("technicianId") UUID technicianId,
                      @Param("excluded") Collection<WorkOrderStatus> excluded);
}
