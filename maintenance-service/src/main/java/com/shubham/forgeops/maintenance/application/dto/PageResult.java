package com.shubham.forgeops.maintenance.application.dto;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;

public record PageResult<T>(List<T> content, int number, int size, long totalElements, int totalPages,
                            boolean first, boolean last)
{
    public <R> PageResult<R> map(Function<? super T, ? extends R> mapper)
    {
        List<R> mapped = new ArrayList<>(content.size());
        content.forEach(value -> mapped.add(mapper.apply(value)));
        return new PageResult<>(mapped, number, size, totalElements,
                totalPages, first, last);
    }
}
