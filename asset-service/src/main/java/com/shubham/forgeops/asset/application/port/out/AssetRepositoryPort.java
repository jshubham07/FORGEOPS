package com.shubham.forgeops.asset.application.port.out;

import com.shubham.forgeops.asset.application.dto.AssetSearch;
import com.shubham.forgeops.asset.application.dto.PageResult;
import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.domain.model.AssetStatus;

import java.util.Optional;
import java.util.UUID;
import java.util.Map;

public interface AssetRepositoryPort
{
    long nextMachineNumber();
    Asset save(Asset asset);
    Optional<Asset> findById(UUID id);
    Optional<Asset> findByMachineId(String machineId);
    PageResult<Asset> findAll(AssetSearch search);
    Map<AssetStatus, Long> countsByStatus();
}
