package com.kbrag.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kbrag.adapters.web.security.ApiKeyFilter;
import com.kbrag.application.port.out.TenantResolver;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class WebSecurityConfig {

    /** Only /api/* requires a key; /health and the API docs stay public. */
    @Bean
    FilterRegistrationBean<ApiKeyFilter> apiKeyFilter(TenantResolver tenantResolver, ObjectMapper objectMapper) {
        FilterRegistrationBean<ApiKeyFilter> registration =
                new FilterRegistrationBean<>(new ApiKeyFilter(tenantResolver, objectMapper));
        registration.addUrlPatterns("/api/*");
        return registration;
    }
}
