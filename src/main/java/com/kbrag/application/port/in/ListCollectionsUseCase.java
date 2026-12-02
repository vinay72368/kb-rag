package com.kbrag.application.port.in;

import com.kbrag.domain.Collection;
import java.util.List;
import java.util.UUID;

public interface ListCollectionsUseCase {

    List<Collection> list(UUID tenantId);
}
