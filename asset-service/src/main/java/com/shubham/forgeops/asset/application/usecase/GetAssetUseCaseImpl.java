package com.shubham.forgeops.asset.application.usecase;

import com.shubham.forgeops.asset.application.port.in.GetAssetUseCase;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.domain.exception.AssetNotFoundException;
import com.shubham.forgeops.asset.domain.model.Asset;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetAssetUseCaseImpl implements GetAssetUseCase
{
    private final AssetRepositoryPort assets;

    public GetAssetUseCaseImpl(AssetRepositoryPort assets)
    {
        this.assets = assets;
    }

    @Override
    public Asset execute(UUID id)
    {
        return assets.findById(id).orElseThrow(() -> new AssetNotFoundException(id));
    }
}
