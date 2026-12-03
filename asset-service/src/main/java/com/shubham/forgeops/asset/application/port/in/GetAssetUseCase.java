package com.shubham.forgeops.asset.application.port.in;

import com.shubham.forgeops.asset.domain.model.Asset;

import java.util.UUID;

public interface GetAssetUseCase
{
    Asset execute(UUID id);
}
