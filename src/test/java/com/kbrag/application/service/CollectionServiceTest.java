package com.kbrag.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.kbrag.application.port.in.CreateCollectionUseCase.Command;
import com.kbrag.application.port.out.CollectionRepository;
import com.kbrag.domain.Collection;
import com.kbrag.domain.DuplicateCollectionException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CollectionServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    private final InMemoryRepository repository = new InMemoryRepository();
    private final CollectionService service =
            new CollectionService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void createsCollectionForTenantWithTrimmedNameAndClockTime() {
        UUID tenant = UUID.randomUUID();

        Collection created = service.create(new Command(tenant, "  handbook  ", "docs"));

        assertThat(created.tenantId()).isEqualTo(tenant);
        assertThat(created.name()).isEqualTo("handbook");
        assertThat(created.createdAt()).isEqualTo(NOW);
    }

    @Test
    void listsOnlyTheRequestedTenantsCollections() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        service.create(new Command(a, "one", null));
        service.create(new Command(b, "two", null));

        assertThat(service.list(a)).extracting(Collection::name).containsExactly("one");
        assertThat(service.list(b)).extracting(Collection::name).containsExactly("two");
    }

    @Test
    void rejectsDuplicateNameWithinTenantButAllowsAcrossTenants() {
        UUID a = UUID.randomUUID();
        service.create(new Command(a, "shared", null));

        assertThatThrownBy(() -> service.create(new Command(a, "shared", null)))
                .isInstanceOf(DuplicateCollectionException.class);
        assertThat(service.create(new Command(UUID.randomUUID(), "shared", null))).isNotNull();
    }

    private static class InMemoryRepository implements CollectionRepository {
        private final List<Collection> store = new ArrayList<>();

        @Override
        public Collection save(Collection collection) {
            boolean exists = store.stream().anyMatch(c ->
                    c.tenantId().equals(collection.tenantId()) && c.name().equals(collection.name()));
            if (exists) {
                throw new DuplicateCollectionException(collection.name());
            }
            store.add(collection);
            return collection;
        }

        @Override
        public List<Collection> findAllByTenant(UUID tenantId) {
            return store.stream().filter(c -> c.tenantId().equals(tenantId)).toList();
        }
    }
}
