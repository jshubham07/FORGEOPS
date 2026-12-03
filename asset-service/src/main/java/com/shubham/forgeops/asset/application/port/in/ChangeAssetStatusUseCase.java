package com.shubham.forgeops.asset.application.port.in;

import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.domain.model.AssetStatus;

import java.util.UUID;

public interface ChangeAssetStatusUseCase
{
    Asset execute(UUID id, AssetStatus status, String correlationId);
}
