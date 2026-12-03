package com.shubham.forgeops.maintenance.infrastructure.persistence.repository;

import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import com.shubham.forgeops.maintenance.domain.model.TechnicianReference;
import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.MachineReferenceJpaEntity;
import com.shubham.forgeops.maintenance.infrastructure.persistence.entity.TechnicianReferenceJpaEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class ReferencePersistenceAdapter implements ReferenceRepositoryPort
{
    private final MachineReferenceJpaRepository machines;
    private final TechnicianReferenceJpaRepository technicians;
    public ReferencePersistenceAdapter(MachineReferenceJpaRepository machines, TechnicianReferenceJpaRepository technicians)
    {
        this.machines = machines;
        this.technicians = technicians;
    }
    @Override
    public Optional<MachineReference> findMachine(UUID id)
    {
        return machines.findById(id).map(ReferencePersistenceAdapter::toDomain);
    }
    @Override
    public Optional<TechnicianReference> findTechnician(UUID id)
    {
        return technicians.findById(id).map(ReferencePersistenceAdapter::toDomain);
    }
    @Override
    public List<MachineReference> listMachines()
    {
        return machines.findAll().stream().map(ReferencePersistenceAdapter::toDomain).toList();
    }
    @Override
    public List<MachineReference> listMachinesForAssistant(int limit, boolean attentionOnly)
    {
        Pageable page = PageRequest.of(0, Math.max(1, limit));
        List<MachineReferenceJpaEntity> selected = attentionOnly
                ? machines.findByStatusNotOrderByMachineIdAsc("OPERATIONAL", page)
                : machines.findAllByOrderByMachineIdAsc(page);
        return selected.stream().map(ReferencePersistenceAdapter::toDomain).toList();
    }
    @Override
    public Map<String, Long> countMachineStatuses()
    {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("OPERATIONAL", machines.countByStatus("OPERATIONAL"));
        counts.put("UNDER_MAINTENANCE", machines.countByStatus("UNDER_MAINTENANCE"));
        counts.put("INACTIVE", machines.countByStatus("INACTIVE"));
        return Map.copyOf(counts);
    }
    @Override
    public List<TechnicianReference> listAssignableTechnicians()
    {
        return technicians.findByActiveTrueAndRoleOrderByDisplayNameAsc("TECHNICIAN").stream().map(ReferencePersistenceAdapter::toDomain).toList();
    }
    @Override
    public void saveMachine(MachineReference reference)
    {
        machines.save(new MachineReferenceJpaEntity(reference.id(), reference.machineId(), reference.name(),
                reference.department(), reference.factoryLocation(), reference.status(), Instant.now()));
    }
    @Override
    public void saveTechnician(TechnicianReference reference)
    {
        technicians.save(new TechnicianReferenceJpaEntity(reference.id(), reference.email(), reference.displayName(),
                reference.role(), reference.active(), Instant.now()));
    }
    private static MachineReference toDomain(MachineReferenceJpaEntity e)
    {
        return new MachineReference(e.getId(), e.getMachineId(), e.getName(), e.getDepartment(), e.getFactoryLocation(), e.getStatus());
    }
    private static TechnicianReference toDomain(TechnicianReferenceJpaEntity e)
    {
        return new TechnicianReference(e.getId(), e.getEmail(), e.getDisplayName(), e.getRole(), e.isActive());
    }
}
