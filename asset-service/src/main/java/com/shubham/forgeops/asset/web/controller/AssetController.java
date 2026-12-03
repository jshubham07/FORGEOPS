package com.shubham.forgeops.asset.web.controller;

import com.shubham.forgeops.asset.application.dto.AssetSearch;
import com.shubham.forgeops.asset.application.port.in.GetAssetSummaryUseCase;
import com.shubham.forgeops.asset.application.dto.PageResult;
import com.shubham.forgeops.asset.application.dto.PageSpec;
import com.shubham.forgeops.asset.application.dto.CreateAssetCommand;
import com.shubham.forgeops.asset.application.dto.UpdateAssetCommand;
import com.shubham.forgeops.asset.application.port.in.ChangeAssetStatusUseCase;
import com.shubham.forgeops.asset.application.port.in.CreateAssetUseCase;
import com.shubham.forgeops.asset.application.port.in.GetAssetUseCase;
import com.shubham.forgeops.asset.application.port.in.SearchAssetsUseCase;
import com.shubham.forgeops.asset.application.port.in.UpdateAssetUseCase;
import com.shubham.forgeops.asset.domain.model.AssetStatus;
import com.shubham.forgeops.asset.web.dto.request.ChangeAssetStatusRequest;
import com.shubham.forgeops.asset.web.dto.request.CreateAssetRequest;
import com.shubham.forgeops.asset.web.dto.request.UpdateAssetRequest;
import com.shubham.forgeops.asset.web.dto.response.AssetResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/assets")
public class AssetController
{
    private final CreateAssetUseCase createAsset;
    private final UpdateAssetUseCase updateAsset;
    private final ChangeAssetStatusUseCase changeStatus;
    private final GetAssetUseCase getAsset;
    private final SearchAssetsUseCase searchAssets;
    private final GetAssetSummaryUseCase getSummary;

    public AssetController(CreateAssetUseCase createAsset, UpdateAssetUseCase updateAsset,
                           ChangeAssetStatusUseCase changeStatus, GetAssetUseCase getAsset,
                           SearchAssetsUseCase searchAssets, GetAssetSummaryUseCase getSummary)
    {
        this.createAsset = createAsset;
        this.updateAsset = updateAsset;
        this.changeStatus = changeStatus;
        this.getAsset = getAsset;
        this.searchAssets = searchAssets;
        this.getSummary = getSummary;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public AssetResponse create(@Valid @RequestBody CreateAssetRequest request,
                                @RequestHeader(name = "X-Correlation-ID", required = false) String correlationId)
    {
        return AssetResponse.from(createAsset.execute(new CreateAssetCommand(request.name(), request.manufacturer(),
                request.modelNumber(), request.serialNumber(), request.department(), request.factoryLocation(),
                request.purchaseDate(), request.installationDate(), request.warrantyExpiryDate(), request.description()),
                correlation(correlationId)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public AssetResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateAssetRequest request,
                                @RequestHeader(name = "X-Correlation-ID", required = false) String correlationId)
    {
        return AssetResponse.from(updateAsset.execute(id, new UpdateAssetCommand(request.name(), request.manufacturer(),
                request.modelNumber(), request.serialNumber(), request.department(), request.factoryLocation(),
                request.purchaseDate(), request.installationDate(), request.warrantyExpiryDate(), request.description()),
                correlation(correlationId)));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public AssetResponse changeStatus(@PathVariable UUID id, @Valid @RequestBody ChangeAssetStatusRequest request,
                                      @RequestHeader(name = "X-Correlation-ID", required = false) String correlationId)
    {
        return AssetResponse.from(changeStatus.execute(id, request.status(), correlation(correlationId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public AssetResponse get(@PathVariable UUID id)
    {
        return AssetResponse.from(getAsset.execute(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public PageResult<AssetResponse> search(
            @RequestParam(required = false) @Size(max = 100) String query,
            @RequestParam(required = false) @Size(max = 120) String department,
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size)
    {
        return searchAssets.execute(new AssetSearch(query, department, status,
                new PageSpec(page, size, "machineId", true))).map(AssetResponse::from);
    }

    @GetMapping("/summary")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public com.shubham.forgeops.asset.application.dto.AssetSummary summary()
    {
        return getSummary.execute();
    }

    private static String correlation(String correlationId)
    {
        return correlationId == null || correlationId.isBlank() ? UUID.randomUUID().toString() : correlationId;
    }
}
