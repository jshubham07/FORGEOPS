package com.shubham.forgeops.maintenance.application.dto;

public record PageSpec(int page, int size, String sortBy, boolean ascending)
{
    public PageSpec
    {
        if (page < 0 || size < 1) throw new IllegalArgumentException("Page and size must be positive.");
    }
}
