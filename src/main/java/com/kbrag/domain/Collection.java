package com.kbrag.domain;

import java.time.Instant;
import java.util.UUID;

public record Collection(
        UUID id, UUID tenantId, String name, String description, Instant createdAt, Instant updatedAt) {

    public static Collection create(UUID tenantId, String name, String description, Instant now) {
        return new Collection(UUID.randomUUID(), tenantId, name, description, now, now);
    }
}
