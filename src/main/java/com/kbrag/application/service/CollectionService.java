package com.kbrag.application.service;

import com.kbrag.application.port.in.CreateCollectionUseCase;
import com.kbrag.application.port.in.ListCollectionsUseCase;
import com.kbrag.application.port.out.CollectionRepository;
import com.kbrag.domain.Collection;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class CollectionService implements CreateCollectionUseCase, ListCollectionsUseCase {

    private final CollectionRepository repository;
    private final Clock clock;

    public CollectionService(CollectionRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public Collection create(Command command) {
        return repository.save(Collection.create(
                command.tenantId(), command.name().strip(), command.description(), clock.instant()));
    }

    @Override
    public List<Collection> list(UUID tenantId) {
        return repository.findAllByTenant(tenantId);
    }
}
