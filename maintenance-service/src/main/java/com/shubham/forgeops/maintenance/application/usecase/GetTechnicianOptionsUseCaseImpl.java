package com.shubham.forgeops.maintenance.application.usecase;

import com.shubham.forgeops.maintenance.application.port.in.GetTechnicianOptionsUseCase;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.TechnicianReference;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GetTechnicianOptionsUseCaseImpl implements GetTechnicianOptionsUseCase
{
    private final ReferenceRepositoryPort references;
    public GetTechnicianOptionsUseCaseImpl(ReferenceRepositoryPort references)
    {
        this.references = references;
    }
    @Override
    public List<TechnicianReference> execute()
    {
        return references.listAssignableTechnicians();
    }
}
