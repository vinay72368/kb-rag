package com.kbrag.application.port.out;

import com.kbrag.domain.Collection;
import java.util.List;
import java.util.UUID;

public interface CollectionRepository {

    /** @throws com.kbrag.domain.DuplicateCollectionException if the tenant already has that name */
    Collection save(Collection collection);

    List<Collection> findAllByTenant(UUID tenantId);
}
