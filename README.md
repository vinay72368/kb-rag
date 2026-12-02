# kb-rag

A multi-tenant retrieval-augmented generation backend built with Java 21, Spring Boot 3 and PostgreSQL + pgvector.

This is the foundation: tenants, hashed API keys, tenant-scoped collections, a health check and generated API docs. Ingestion, search and answering come next (see the [Roadmap](#roadmap)).

## Architecture

The code follows a hexagonal layout. The domain and use cases know nothing about HTTP or SQL; adapters plug into ports.

```mermaid
flowchart LR
    client([Client]) -->|X-API-Key| filter

    subgraph web [adapters.web]
        filter[ApiKeyFilter] --> controller[CollectionController]
        controller --- errors[GlobalExceptionHandler<br/>RFC 7807]
    end

    subgraph app [application]
        inPorts[[in ports<br/>Create / List collections]] --> service[CollectionService]
        service --> outPorts[[out ports<br/>CollectionRepository<br/>TenantResolver]]
    end

    subgraph persistence [adapters.persistence]
        jdbc[Jdbc repositories]
    end

    domain[(domain)]
    db[(PostgreSQL + pgvector)]

    controller --> inPorts
    filter -. resolves tenant .-> outPorts
    outPorts --> jdbc --> db
    service --- domain
```

Every query is scoped by `tenant_id`, and the tenant comes only from the authenticated API key, never from request input.

## Quickstart

Requirements: Docker, plus JDK 21 and Maven if you want to run the tests locally.

```bash
cp .env.example .env
make up          # builds the app image, starts Postgres (pgvector) and the app
curl localhost:8080/health
```

Create a tenant and an API key. Keys are stored as SHA-256 hashes, so hash yours when inserting it:

```bash
docker compose exec db psql -U kbrag -d kbrag -c "
  INSERT INTO tenants (id, name) VALUES ('11111111-1111-1111-1111-111111111111', 'acme');
  INSERT INTO api_keys (tenant_id, name, key_hash)
  VALUES ('11111111-1111-1111-1111-111111111111', 'dev',
          encode(sha256('my-secret-key'::bytea), 'hex'));"
```

Use it:

```bash
curl -X POST localhost:8080/api/v1/collections \
  -H 'X-API-Key: my-secret-key' -H 'Content-Type: application/json' \
  -d '{"name": "handbook", "description": "Employee handbook"}'

curl localhost:8080/api/v1/collections -H 'X-API-Key: my-secret-key'
```

API docs: <http://localhost:8080/swagger-ui.html> (spec at `/v3/api-docs`).

Errors are returned as `application/problem+json` (RFC 7807).

## Development

| Command     | What it does                                            |
|-------------|---------------------------------------------------------|
| `make up`   | Build and start the app and database                    |
| `make down` | Stop the stack                                          |
| `make test` | Run unit and integration tests (integration needs Docker) |

The integration test starts a throwaway pgvector container with Testcontainers and checks that one tenant cannot see another tenant's collections.

## Roadmap

- Document ingestion
- Chunking strategies
- Embeddings
- Hybrid search (vector + keyword)
- Query and answer with citations
- Streaming responses
- Evals
- Usage metering
- Caching
- Observability

## License

Released under the [MIT License](LICENSE).
