package com.shubham.forgeops.asset.infrastructure;

import com.shubham.forgeops.asset.application.dto.AssetSearch;
import com.shubham.forgeops.asset.application.dto.PageSpec;
import com.shubham.forgeops.asset.infrastructure.persistence.entity.AssetJpaEntity;
import com.shubham.forgeops.asset.infrastructure.persistence.repository.AssetJpaRepository;
import com.shubham.forgeops.asset.infrastructure.persistence.repository.AssetPersistenceAdapter;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssetPersistenceAdapterTest
{

    @Test
    void normalizesDepartmentBeforeTheSearchQuery()
    {
        AssetJpaRepository repository = mock(AssetJpaRepository.class);
        when(repository.search(isNull(), eq("machining"), isNull(), any(Pageable.class)))
                .thenReturn(Page.<AssetJpaEntity>empty());
        AssetPersistenceAdapter adapter = new AssetPersistenceAdapter(repository, mock(EntityManager.class));

        adapter.findAll(new AssetSearch(null, " Machining ", null, new PageSpec(0, 20, "machineId", true)));

        verify(repository).search(isNull(), eq("machining"), isNull(), any(Pageable.class));
    }

}
