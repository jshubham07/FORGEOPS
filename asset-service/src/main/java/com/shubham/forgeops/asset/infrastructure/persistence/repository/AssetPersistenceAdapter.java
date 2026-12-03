package com.shubham.forgeops.asset.infrastructure.persistence.repository;

import com.shubham.forgeops.asset.application.dto.AssetSearch;
import com.shubham.forgeops.asset.application.dto.PageResult;
import com.shubham.forgeops.asset.application.port.out.AssetRepositoryPort;
import com.shubham.forgeops.asset.domain.model.Asset;
import com.shubham.forgeops.asset.infrastructure.persistence.entity.AssetJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import com.shubham.forgeops.asset.domain.model.AssetStatus;

@Component
public class AssetPersistenceAdapter implements AssetRepositoryPort
{
    private final AssetJpaRepository repository;
    private final EntityManager entityManager;

    public AssetPersistenceAdapter(AssetJpaRepository repository, EntityManager entityManager)
    {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public long nextMachineNumber()
    {
        return ((Number) entityManager.createNativeQuery("select nextval('machine_id_seq')").getSingleResult()).longValue();
    }

    @Override
    public Asset save(Asset asset)
    {
        return toDomain(repository.save(toEntity(asset)));
    }

    @Override
    public Optional<Asset> findById(UUID id)
    {
        return repository.findById(id).map(AssetPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<Asset> findByMachineId(String machineId)
    {
        return repository.findByMachineId(machineId).map(AssetPersistenceAdapter::toDomain);
    }

    @Override
    public PageResult<Asset> findAll(AssetSearch search)
    {
        String query = search.query() == null || search.query().isBlank()
                ? null : "%" + search.query().trim().toLowerCase() + "%";
        String department = search.department() == null || search.department().isBlank()
                ? null : search.department().trim().toLowerCase(Locale.ROOT);
        Sort sort = Sort.by(search.page().ascending() ? Sort.Direction.ASC : Sort.Direction.DESC, search.page().sortBy());
        Page<Asset> result = repository.search(query, department, search.status(),
                PageRequest.of(search.page().page(), search.page().size(), sort)).map(AssetPersistenceAdapter::toDomain);
        return new PageResult<>(result.getContent(), result.getNumber(), result.getSize(), result.getTotalElements(),
                result.getTotalPages(), result.isFirst(), result.isLast());
    }

    @Override
    public Map<AssetStatus, Long> countsByStatus()
    {
        Map<AssetStatus, Long> counts = new EnumMap<>(AssetStatus.class);
        repository.countsByStatus().forEach(row -> counts.put((AssetStatus) row[0], (Long) row[1]));
        return counts;
    }

    private static AssetJpaEntity toEntity(Asset asset)
    {
        return new AssetJpaEntity(asset.id(), asset.machineId(), asset.name(), asset.manufacturer(),
                asset.modelNumber(), asset.serialNumber(), asset.department(), asset.factoryLocation(),
                asset.purchaseDate(), asset.installationDate(), asset.warrantyExpiryDate(), asset.description(),
                asset.status(), asset.lastMaintenanceDate(), asset.lastMaintenanceEventAt(), asset.createdAt(), asset.updatedAt());
    }

    private static Asset toDomain(AssetJpaEntity entity)
    {
        return new Asset(entity.getId(), entity.getMachineId(), entity.getName(), entity.getManufacturer(),
                entity.getModelNumber(), entity.getSerialNumber(), entity.getDepartment(), entity.getFactoryLocation(),
                entity.getPurchaseDate(), entity.getInstallationDate(), entity.getWarrantyExpiryDate(),
                entity.getDescription(), entity.getStatus(), entity.getLastMaintenanceDate(), entity.getLastMaintenanceEventAt(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
