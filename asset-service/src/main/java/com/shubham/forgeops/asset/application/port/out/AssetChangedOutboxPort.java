package com.shubham.forgeops.asset.application.port.out;

import com.shubham.forgeops.asset.domain.model.Asset;

public interface AssetChangedOutboxPort
{
    void enqueue(Asset asset, String correlationId);
}
