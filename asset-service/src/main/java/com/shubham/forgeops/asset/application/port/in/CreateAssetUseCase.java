package com.shubham.forgeops.asset.application.port.in;

import com.shubham.forgeops.asset.application.dto.CreateAssetCommand;
import com.shubham.forgeops.asset.domain.model.Asset;

public interface CreateAssetUseCase
{
    Asset execute(CreateAssetCommand command, String correlationId);
}
