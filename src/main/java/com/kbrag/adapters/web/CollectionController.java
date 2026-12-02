package com.kbrag.adapters.web;

import com.kbrag.adapters.web.dto.CollectionResponse;
import com.kbrag.adapters.web.dto.CreateCollectionRequest;
import com.kbrag.adapters.web.security.TenantContext;
import com.kbrag.application.port.in.CreateCollectionUseCase;
import com.kbrag.application.port.in.ListCollectionsUseCase;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/collections")
@Tag(name = "Collections")
@SecurityRequirement(name = "apiKey")
public class CollectionController {

    private final CreateCollectionUseCase createCollection;
    private final ListCollectionsUseCase listCollections;

    public CollectionController(CreateCollectionUseCase createCollection, ListCollectionsUseCase listCollections) {
        this.createCollection = createCollection;
        this.listCollections = listCollections;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionResponse create(@Valid @RequestBody CreateCollectionRequest request) {
        var command = new CreateCollectionUseCase.Command(
                TenantContext.require(), request.name(), request.description());
        return CollectionResponse.from(createCollection.create(command));
    }

    @GetMapping
    public List<CollectionResponse> list() {
        return listCollections.list(TenantContext.require()).stream()
                .map(CollectionResponse::from)
                .toList();
    }
}
