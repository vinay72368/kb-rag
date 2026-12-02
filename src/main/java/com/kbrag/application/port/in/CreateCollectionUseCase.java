package com.kbrag.application.port.in;

import com.kbrag.domain.Collection;
import java.util.UUID;

public interface CreateCollectionUseCase {

    Collection create(Command command);

    record Command(UUID tenantId, String name, String description) {}
}
