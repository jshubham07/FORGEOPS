package com.shubham.forgeops.asset.application.usecase;

import com.shubham.forgeops.asset.application.dto.UpdateAssetCommand;
import com.shubham.forgeops.asset.application.port.in.UpdateAssetUseCase;
import com.shubham.forgeops.asset.application.port.out.AssetChangedOutboxPort;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.domain.exception.AssetNotFoundException;
import com.shubham.forgeops.asset.domain.model.Asset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class UpdateAssetUseCaseImpl implements UpdateAssetUseCase
{
    private final AssetRepositoryPort assets;
    private final AssetChangedOutboxPort outbox;
    private final Clock clock;

    public UpdateAssetUseCaseImpl(AssetRepositoryPort assets, AssetChangedOutboxPort outbox, Clock clock)
    {
        this.assets = assets;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Asset execute(UUID id, UpdateAssetCommand command, String correlationId)
    {
        Asset current = assets.findById(id).orElseThrow(() -> new AssetNotFoundException(id));
        Asset updated = current.updateProfile(command.name().trim(), clean(command.manufacturer()),
                clean(command.modelNumber()), clean(command.serialNumber()), command.department().trim(),
                command.factoryLocation().trim(), command.purchaseDate(), command.installationDate(),
                command.warrantyExpiryDate(), clean(command.description()), clock.instant());
        Asset saved = assets.save(updated);
        outbox.enqueue(saved, correlationId);
        return saved;
    }

    private static String clean(String value)
    {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
