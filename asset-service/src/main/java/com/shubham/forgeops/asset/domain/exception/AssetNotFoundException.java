package com.shubham.forgeops.asset.domain.exception;

import java.util.UUID;

public class AssetNotFoundException extends RuntimeException
{
    public AssetNotFoundException(UUID id)
    {
        super("Machine was not found: " + id);
    }
}
