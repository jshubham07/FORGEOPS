package com.shubham.forgeops.asset.application.dto;

import com.shubham.forgeops.asset.domain.model.AssetStatus;

public record AssetSearch(String query, String department, AssetStatus status, PageSpec page)
{
}
