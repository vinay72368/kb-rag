package com.kbrag;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kbrag.adapters.web.security.ApiKeyFilter;
import com.kbrag.domain.ApiKeyHasher;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TenantIsolationIntegrationTest {

    private static final String KEY_A = "key-for-tenant-a";
    private static final String KEY_B = "key-for-tenant-b";
    private static final String REVOKED_KEY = "key-that-was-revoked";

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"));

    @Autowired
    MockMvc mvc;

    @BeforeAll
    static void seed(@Autowired JdbcClient jdbc) {
        UUID tenantA = insertTenant(jdbc, "tenant-a");
        UUID tenantB = insertTenant(jdbc, "tenant-b");
        insertKey(jdbc, tenantA, KEY_A, false);
        insertKey(jdbc, tenantB, KEY_B, false);
        insertKey(jdbc, tenantB, REVOKED_KEY, true);
    }

    @Test
    void tenantCannotSeeAnotherTenantsCollections() throws Exception {
        createCollection(KEY_A, "a-private").andExpect(status().isCreated());

        mvc.perform(get("/api/v1/collections").header(ApiKeyFilter.HEADER, KEY_B))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mvc.perform(get("/api/v1/collections").header(ApiKeyFilter.HEADER, KEY_A))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("a-private"));
    }

    @Test
    void sameNameIsAllowedAcrossTenantsButNotWithinOne() throws Exception {
        createCollection(KEY_A, "shared-name").andExpect(status().isCreated());
        createCollection(KEY_B, "shared-name").andExpect(status().isCreated());
        createCollection(KEY_A, "shared-name")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"));
    }

    @Test
    void requestsWithoutAValidKeyAreRejected() throws Exception {
        mvc.perform(get("/api/v1/collections"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        mvc.perform(get("/api/v1/collections").header(ApiKeyFilter.HEADER, "nope"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/collections").header(ApiKeyFilter.HEADER, REVOKED_KEY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthAndDocsArePublic() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions createCollection(String key, String name)
            throws Exception {
        return mvc.perform(post("/api/v1/collections")
                .header(ApiKeyFilter.HEADER, key)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\"}"));
    }

    private static UUID insertTenant(JdbcClient jdbc, String name) {
        UUID id = UUID.randomUUID();
        jdbc.sql("INSERT INTO tenants (id, name) VALUES (:id, :name)")
                .param("id", id).param("name", name).update();
        return id;
    }

    private static void insertKey(JdbcClient jdbc, UUID tenantId, String rawKey, boolean revoked) {
        jdbc.sql("""
                INSERT INTO api_keys (tenant_id, name, key_hash, revoked_at)
                VALUES (:tenant, 'test', :hash, CASE WHEN :revoked THEN now() END)
                """)
                .param("tenant", tenantId)
                .param("hash", ApiKeyHasher.hash(rawKey))
                .param("revoked", revoked)
                .update();
    }
}
