package com.kbrag.adapters.persistence;

import com.kbrag.application.port.out.CollectionRepository;
import com.kbrag.domain.Collection;
import com.kbrag.domain.DuplicateCollectionException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcCollectionRepository implements CollectionRepository {

    private final JdbcClient jdbc;

    JdbcCollectionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Collection save(Collection c) {
        try {
            jdbc.sql("""
                    INSERT INTO collections (id, tenant_id, name, description, created_at, updated_at)
                    VALUES (:id, :tenantId, :name, :description, :createdAt, :updatedAt)
                    """)
                    .param("id", c.id())
                    .param("tenantId", c.tenantId())
                    .param("name", c.name())
                    .param("description", c.description())
                    .param("createdAt", OffsetDateTime.ofInstant(c.createdAt(), ZoneOffset.UTC))
                    .param("updatedAt", OffsetDateTime.ofInstant(c.updatedAt(), ZoneOffset.UTC))
                    .update();
            return c;
        } catch (DuplicateKeyException e) {
            throw new DuplicateCollectionException(c.name());
        }
    }

    @Override
    public List<Collection> findAllByTenant(UUID tenantId) {
        return jdbc.sql("""
                SELECT id, tenant_id, name, description, created_at, updated_at
                FROM collections
                WHERE tenant_id = :tenantId
                ORDER BY created_at, name
                """)
                .param("tenantId", tenantId)
                .query((rs, rowNum) -> new Collection(
                        rs.getObject("id", UUID.class),
                        rs.getObject("tenant_id", UUID.class),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getObject("created_at", OffsetDateTime.class).toInstant(),
                        rs.getObject("updated_at", OffsetDateTime.class).toInstant()))
                .list();
    }
}
