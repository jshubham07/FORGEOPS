package com.shubham.forgeops.asset.application.usecase;

import com.shubham.forgeops.asset.application.dto.AssetSearch;
import com.shubham.forgeops.asset.application.dto.PageResult;
import com.shubham.forgeops.asset.application.port.in.SearchAssetsUseCase;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.domain.model.Asset;
import org.springframework.stereotype.Service;

@Service
public class SearchAssetsUseCaseImpl implements SearchAssetsUseCase
{
    private final AssetRepositoryPort assets;

    public SearchAssetsUseCaseImpl(AssetRepositoryPort assets)
    {
        this.assets = assets;
    }

    @Override
    public PageResult<Asset> execute(AssetSearch search)
    {
        return assets.findAll(search);
    }
}
