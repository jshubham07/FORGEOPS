package com.shubham.forgeops.asset.web.dto.response;

import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.domain.model.AssetStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AssetResponse(UUID id, String machineId, String name, String manufacturer, String modelNumber,
                            String serialNumber, String department, String factoryLocation, LocalDate purchaseDate,
                            LocalDate installationDate, LocalDate warrantyExpiryDate, String description,
                            AssetStatus status, LocalDate lastMaintenanceDate, Instant createdAt, Instant updatedAt)
{
    public static AssetResponse from(Asset asset)
    {
        return new AssetResponse(asset.id(), asset.machineId(), asset.name(), asset.manufacturer(),
                asset.modelNumber(), asset.serialNumber(), asset.department(), asset.factoryLocation(),
                asset.purchaseDate(), asset.installationDate(), asset.warrantyExpiryDate(), asset.description(),
                asset.status(), asset.lastMaintenanceDate(), asset.createdAt(), asset.updatedAt());
    }
}
