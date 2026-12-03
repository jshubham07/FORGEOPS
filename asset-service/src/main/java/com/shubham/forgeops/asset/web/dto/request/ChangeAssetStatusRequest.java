package com.shubham.forgeops.asset.web.dto.request;

import com.shubham.forgeops.asset.domain.model.AssetStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeAssetStatusRequest(@NotNull AssetStatus status)
{
}
