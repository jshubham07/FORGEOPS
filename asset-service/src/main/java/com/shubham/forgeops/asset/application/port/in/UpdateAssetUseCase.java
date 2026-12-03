package com.shubham.forgeops.asset.application.port.in;

import com.shubham.forgeops.asset.application.dto.UpdateAssetCommand;
import com.shubham.forgeops.asset.domain.model.Asset;

import java.util.UUID;

public interface UpdateAssetUseCase
{
    Asset execute(UUID id, UpdateAssetCommand command, String correlationId);
}
