package com.kbrag.adapters.web.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.kbrag.application.port.out.TenantResolver;
import com.kbrag.domain.ApiKeyHasher;
import jakarta.servlet.FilterChain;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class ApiKeyFilterTest {

    private static final UUID TENANT = UUID.randomUUID();
    private static final String KEY = "secret-key";

    private final TenantResolver resolver = hash ->
            ApiKeyHasher.hash(KEY).equals(hash) ? Optional.of(TENANT) : Optional.empty();
    private final ApiKeyFilter filter =
            new ApiKeyFilter(resolver, Jackson2ObjectMapperBuilder.json().build());

    @Test
    void bindsTenantForValidKeyAndClearsAfterwards() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/collections");
        request.addHeader(ApiKeyFilter.HEADER, KEY);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<UUID> seen = new AtomicReference<>();
        FilterChain chain = (req, res) -> seen.set(TenantContext.require());

        filter.doFilter(request, response, chain);

        assertThat(seen.get()).isEqualTo(TENANT);
        assertThat(response.getStatus()).isEqualTo(200);
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class, TenantContext::require);
    }

    @Test
    void rejectsMissingKey() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(new MockHttpServletRequest("GET", "/api/v1/collections"), response, (req, res) -> {
            throw new AssertionError("chain must not run");
        });

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith("application/problem+json");
        assertThat(response.getContentAsString()).contains("\"status\":401");
    }

    @Test
    void rejectsUnknownKey() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/collections");
        request.addHeader(ApiKeyFilter.HEADER, "wrong");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
            throw new AssertionError("chain must not run");
        });

        assertThat(response.getStatus()).isEqualTo(401);
    }
}
