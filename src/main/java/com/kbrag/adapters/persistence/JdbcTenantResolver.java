package com.kbrag.adapters.persistence;

import com.kbrag.application.port.out.TenantResolver;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcTenantResolver implements TenantResolver {

    private final JdbcClient jdbc;

    JdbcTenantResolver(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<UUID> findTenantIdByKeyHash(String keyHash) {
        return jdbc.sql("SELECT tenant_id FROM api_keys WHERE key_hash = :hash AND revoked_at IS NULL")
                .param("hash", keyHash)
                .query(UUID.class)
                .optional();
    }
}
