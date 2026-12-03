package com.shubham.forgeops.asset.infrastructure.persistence.entity;

import com.shubham.forgeops.asset.domain.model.AssetStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Entity
@Table(name = "assets")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AssetJpaEntity
{
    @Id
    private UUID id;
    @Column(name = "machine_id", nullable = false, unique = true, length = 16)
    private String machineId;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(length = 160)
    private String manufacturer;
    @Column(name = "model_number", length = 120)
    private String modelNumber;
    @Column(name = "serial_number", length = 512)
    @Convert(converter = com.shubham.forgeops.asset.infrastructure.persistence.converter.AesGcmStringConverter.class)
    private String serialNumber;
    @Column(nullable = false, length = 120)
    private String department;
    @Column(name = "factory_location", nullable = false, length = 180)
    private String factoryLocation;
    private LocalDate purchaseDate;
    private LocalDate installationDate;
    private LocalDate warrantyExpiryDate;
    @Column(length = 4000)
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AssetStatus status;
    private LocalDate lastMaintenanceDate;
    @Column(name = "last_maintenance_event_at")
    private Instant lastMaintenanceEventAt;
    @Column(nullable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Instant updatedAt;

    public AssetJpaEntity(UUID id, String machineId, String name, String manufacturer, String modelNumber,
                          String serialNumber, String department, String factoryLocation, LocalDate purchaseDate,
                          LocalDate installationDate, LocalDate warrantyExpiryDate, String description,
                          AssetStatus status, LocalDate lastMaintenanceDate, Instant lastMaintenanceEventAt,
                          Instant createdAt, Instant updatedAt)
    {
        this.id = id;
        this.machineId = machineId;
        this.name = name;
        this.manufacturer = manufacturer;
        this.modelNumber = modelNumber;
        this.serialNumber = serialNumber;
        this.department = department;
        this.factoryLocation = factoryLocation;
        this.purchaseDate = purchaseDate;
        this.installationDate = installationDate;
        this.warrantyExpiryDate = warrantyExpiryDate;
        this.description = description;
        this.status = status;
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.lastMaintenanceEventAt = lastMaintenanceEventAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
