package com.shubham.forgeops.maintenance.application.port.out;

import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import com.shubham.forgeops.maintenance.domain.model.TechnicianReference;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface ReferenceRepositoryPort
{
    Optional<MachineReference> findMachine(UUID id);
    Optional<TechnicianReference> findTechnician(UUID id);
    List<MachineReference> listMachines();
    List<MachineReference> listMachinesForAssistant(int limit, boolean attentionOnly);
    Map<String, Long> countMachineStatuses();
    List<TechnicianReference> listAssignableTechnicians();
    void saveMachine(MachineReference reference);
    void saveTechnician(TechnicianReference reference);
}
