package com.shubham.forgeops.asset.application.port.in;

import com.shubham.forgeops.asset.application.dto.AssetSearch;
import com.shubham.forgeops.asset.application.dto.PageResult;
import com.shubham.forgeops.asset.domain.model.Asset;

public interface SearchAssetsUseCase
{
    PageResult<Asset> execute(AssetSearch search);
}
