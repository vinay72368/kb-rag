package com.kbrag.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface TenantResolver {

    /** Returns the owning tenant of an active (non-revoked) key, identified by its hash. */
    Optional<UUID> findTenantIdByKeyHash(String keyHash);
}
