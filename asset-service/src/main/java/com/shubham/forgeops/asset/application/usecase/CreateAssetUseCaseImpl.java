package com.shubham.forgeops.asset.application.usecase;

import com.shubham.forgeops.asset.application.dto.CreateAssetCommand;
import com.shubham.forgeops.asset.application.port.in.CreateAssetUseCase;
import com.shubham.forgeops.asset.application.port.out.AssetChangedOutboxPort;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.domain.model.AssetStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class CreateAssetUseCaseImpl implements CreateAssetUseCase
{
    private final AssetRepositoryPort assets;
    private final AssetChangedOutboxPort outbox;
    private final Clock clock;

    public CreateAssetUseCaseImpl(AssetRepositoryPort assets, AssetChangedOutboxPort outbox, Clock clock)
    {
        this.assets = assets;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Asset execute(CreateAssetCommand command, String correlationId)
    {
        Instant now = clock.instant();
        long number = assets.nextMachineNumber();
        Asset asset = new Asset(UUID.randomUUID(), "MCH-%06d".formatted(number), command.name().trim(),
                clean(command.manufacturer()), clean(command.modelNumber()), clean(command.serialNumber()),
                command.department().trim(), command.factoryLocation().trim(), command.purchaseDate(),
                command.installationDate(), command.warrantyExpiryDate(), clean(command.description()),
                AssetStatus.OPERATIONAL, null, null, now, now);
        Asset saved = assets.save(asset);
        outbox.enqueue(saved, correlationId);
        return saved;
    }

    private static String clean(String value)
    {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
