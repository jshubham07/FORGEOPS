package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.GetMachineOptionsUseCase;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GetMachineOptionsUseCaseImpl implements GetMachineOptionsUseCase
{
    private final ReferenceRepositoryPort references;
    public GetMachineOptionsUseCaseImpl(ReferenceRepositoryPort references)
    {
        this.references = references;
    }
    @Override
    public List<MachineReference> execute()
    {
        return references.listMachines().stream().filter(MachineReference::isAvailableForWork).toList();
    }
}
