package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.MachineReferenceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.UUID;

public interface MachineReferenceJpaRepository extends JpaRepository<MachineReferenceJpaEntity, UUID>
{
    List<MachineReferenceJpaEntity> findAllByOrderByMachineIdAsc(Pageable pageable);
    List<MachineReferenceJpaEntity> findByStatusNotOrderByMachineIdAsc(String status, Pageable pageable);
    long countByStatus(String status);
}
