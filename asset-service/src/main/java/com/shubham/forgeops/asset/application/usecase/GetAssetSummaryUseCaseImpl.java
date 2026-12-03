package com.shubham.forgeops.asset.application.usecase;

import com.shubham.forgeops.asset.application.dto.AssetSummary;
import com.shubham.forgeops.asset.application.port.in.GetAssetSummaryUseCase;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.domain.model.AssetStatus;
import org.springframework.stereotype.Service;

@Service
public class GetAssetSummaryUseCaseImpl implements GetAssetSummaryUseCase
{
    private final AssetRepositoryPort assets;
    public GetAssetSummaryUseCaseImpl(AssetRepositoryPort assets)
    {
        this.assets = assets;
    }
    @Override
    public AssetSummary execute()
    {
        var counts = assets.countsByStatus();
        long operational = counts.getOrDefault(AssetStatus.OPERATIONAL, 0L);
        long maintenance = counts.getOrDefault(AssetStatus.UNDER_MAINTENANCE, 0L);
        long inactive = counts.getOrDefault(AssetStatus.INACTIVE, 0L);
        return new AssetSummary(operational + maintenance + inactive, operational, maintenance, inactive);
    }
}
