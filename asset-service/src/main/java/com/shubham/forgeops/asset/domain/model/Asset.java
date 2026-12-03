package com.shubham.forgeops.asset.domain.model;

import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

public record Asset(
        UUID id,
        String machineId,
        String name,
        String manufacturer,
        String modelNumber,
        String serialNumber,
        String department,
        String factoryLocation,
        LocalDate purchaseDate,
        LocalDate installationDate,
        LocalDate warrantyExpiryDate,
        String description,
        AssetStatus status,
        LocalDate lastMaintenanceDate,
        Instant lastMaintenanceEventAt,
        Instant createdAt,
        Instant updatedAt
)
{
    public Asset updateProfile(String name, String manufacturer, String modelNumber, String serialNumber,
                               String department, String factoryLocation, LocalDate purchaseDate,
                               LocalDate installationDate, LocalDate warrantyExpiryDate, String description,
                               Instant now)
    {
        return new Asset(id, machineId, name, manufacturer, modelNumber, serialNumber, department,
                factoryLocation, purchaseDate, installationDate, warrantyExpiryDate, description,
                status, lastMaintenanceDate, lastMaintenanceEventAt, createdAt, now);
    }

    public Asset changeStatus(AssetStatus newStatus, Instant now)
    {
        if (status == AssetStatus.UNDER_MAINTENANCE && newStatus == AssetStatus.INACTIVE)
        {
            throw new IllegalStateException("A machine under maintenance cannot be deactivated.");
        }
        return new Asset(id, machineId, name, manufacturer, modelNumber, serialNumber, department,
                factoryLocation, purchaseDate, installationDate, warrantyExpiryDate, description,
                newStatus, lastMaintenanceDate, lastMaintenanceEventAt, createdAt, now);
    }

    public Asset maintenanceStarted(Instant eventOccurredAt, Instant now)
    {
        if (isStale(eventOccurredAt)) return this;
        if (status == AssetStatus.INACTIVE)
        {
            return copyMaintenanceStatus(status, lastMaintenanceDate, eventOccurredAt, now);
        }
        return copyMaintenanceStatus(AssetStatus.UNDER_MAINTENANCE, lastMaintenanceDate, eventOccurredAt, now);
    }

    public Asset maintenanceCompleted(LocalDate completedOn, Instant eventOccurredAt, Instant now)
    {
        if (isStale(eventOccurredAt)) return this;
        AssetStatus nextStatus = status == AssetStatus.INACTIVE ? AssetStatus.INACTIVE : AssetStatus.OPERATIONAL;
        return copyMaintenanceStatus(nextStatus, completedOn, eventOccurredAt, now);
    }

    private boolean isStale(Instant eventOccurredAt)
    {
        return eventOccurredAt != null && lastMaintenanceEventAt != null && eventOccurredAt.isBefore(lastMaintenanceEventAt);
    }

    private Asset copyMaintenanceStatus(AssetStatus nextStatus, LocalDate maintenanceDate,
                                        Instant eventOccurredAt, Instant now)
    {
        return new Asset(id, machineId, name, manufacturer, modelNumber, serialNumber, department,
                factoryLocation, purchaseDate, installationDate, warrantyExpiryDate, description,
                nextStatus, maintenanceDate, eventOccurredAt == null ? lastMaintenanceEventAt : eventOccurredAt,
                createdAt, now);
    }
}
