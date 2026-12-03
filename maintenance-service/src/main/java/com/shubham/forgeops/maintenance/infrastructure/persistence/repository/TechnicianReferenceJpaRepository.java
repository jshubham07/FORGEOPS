package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.TechnicianReferenceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface TechnicianReferenceJpaRepository extends JpaRepository<TechnicianReferenceJpaEntity, UUID>
{
    List<TechnicianReferenceJpaEntity> findByActiveTrueAndRoleOrderByDisplayNameAsc(String role);
}
