package com.shubham.forgeops.asset.infrastructure.persistence.repository;

import com.shubham.forgeops.asset.domain.model.AssetStatus;
import com.shubham.forgeops.asset.infrastructure.persistence.entity.AssetJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface AssetJpaRepository extends JpaRepository<AssetJpaEntity, UUID>
{
    java.util.Optional<AssetJpaEntity> findByMachineId(String machineId);

    @Query("""
            select a from AssetJpaEntity a
            where (:query is null or lower(a.machineId) like :query or lower(a.name) like :query
                or lower(coalesce(a.manufacturer, '')) like :query or lower(coalesce(a.modelNumber, '')) like :query)
              and (:department is null or lower(a.department) = :department)
              and (:status is null or a.status = :status)
            """)
    Page<AssetJpaEntity> search(@Param("query") String query, @Param("department") String department,
                                @Param("status") AssetStatus status, Pageable pageable);

    @Query("select a.status, count(a) from AssetJpaEntity a group by a.status")
    java.util.List<Object[]> countsByStatus();
}
