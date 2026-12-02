package com.kbrag.adapters.web.dto;

import com.kbrag.domain.Collection;
import java.time.Instant;
import java.util.UUID;

public record CollectionResponse(
        UUID id, String name, String description, Instant createdAt, Instant updatedAt) {

    public static CollectionResponse from(Collection c) {
        return new CollectionResponse(c.id(), c.name(), c.description(), c.createdAt(), c.updatedAt());
    }
}
