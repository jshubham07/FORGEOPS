package com.shubham.forgeops.asset.application.usecase;

import com.shubham.forgeops.asset.application.port.in.ChangeAssetStatusUseCase;
import com.shubham.forgeops.asset.application.port.out.AssetChangedOutboxPort;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.domain.exception.AssetNotFoundException;
import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.domain.model.AssetStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class ChangeAssetStatusUseCaseImpl implements ChangeAssetStatusUseCase
{
    private final AssetRepositoryPort assets;
    private final AssetChangedOutboxPort outbox;
    private final Clock clock;

    public ChangeAssetStatusUseCaseImpl(AssetRepositoryPort assets, AssetChangedOutboxPort outbox, Clock clock)
    {
        this.assets = assets;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Asset execute(UUID id, AssetStatus status, String correlationId)
    {
        Asset current = assets.findById(id).orElseThrow(() -> new AssetNotFoundException(id));
        Asset changed = current.changeStatus(status, clock.instant());
        Asset saved = assets.save(changed);
        outbox.enqueue(saved, correlationId);
        return saved;
    }
}
