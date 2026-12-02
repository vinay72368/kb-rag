package com.kbrag.adapters.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.kbrag.adapters.web.security.TenantContext;
import com.kbrag.application.port.in.CreateCollectionUseCase;
import com.kbrag.application.port.in.ListCollectionsUseCase;
import com.kbrag.domain.DuplicateCollectionException;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CollectionController.class)
class CollectionControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    CreateCollectionUseCase createCollection;

    @MockBean
    ListCollectionsUseCase listCollections;

    @BeforeEach
    void bindTenant() {
        TenantContext.set(UUID.randomUUID());
    }

    @AfterEach
    void unbindTenant() {
        TenantContext.clear();
    }

    @Test
    void blankNameYieldsProblemDetailWithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/collections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void duplicateNameYieldsConflictProblemDetail() throws Exception {
        when(createCollection.create(any())).thenThrow(new DuplicateCollectionException("dup"));

        mvc.perform(post("/api/v1/collections")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"dup\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflict"));
    }
}
