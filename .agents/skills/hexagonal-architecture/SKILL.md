---
name: hexagonal-architecture
description: Design and implement Ports and Adapters across the ProcureFlow Spring Boot monolith. Use for backend package organization, use cases, ports, adapters, JPA mapping, transactions, and tests.
---

# Hexagonal Architecture

## Architecture and responsibilities

Use Ports and Adapters across the entire backend, including simple CRUD, in one deployable Spring Boot monolith. Do not introduce Spring Modulith, hybrid Layered / Hexagonal architecture or microservices.

| Area | Responsibility |
| --- | --- |
| `domain` | Pure Java business models, aggregate boundaries, behavior and invariants. Keep Spring, JPA, HTTP, Application and Infrastructure out of its dependencies. |
| `application` | Input and output ports and Application Services. Coordinate use cases, domain behavior, authorization and transaction boundaries. Keep JPA, HTTP and concrete adapters out of this area. |
| `infrastructure` | Incoming and outgoing adapters, HTTP DTOs, persistence entities, Spring Data repositories and technical configuration. Translate at the boundaries. |

Protect aggregate invariants through the aggregate root. Add a Domain Service only when required business behavior has no natural home in the domain model.

## Packages and naming

Use Architecture First. Use the following structure as a reference and add feature subpackages within these areas when useful. Create a package when it has a responsibility and contains code.

```text
<base package>/
├── domain/
│   ├── model/
│   ├── valueobject/
│   ├── exception/
│   └── service/
├── application/
│   ├── port/
│   │   ├── in/
│   │   └── out/
│   └── service/
└── infrastructure/
    ├── adapter/
    │   ├── in/
    │   │   └── web/
    │   └── out/
    │       └── persistence/
    ├── security/
    └── config/
```

Use business names for input ports and use-case methods. Name output ports for the capability the core needs. Use names such as `Controller`, `JpaAdapter`, `JpaEntity` and `JpaRepository` for technical roles. Avoid generic base classes.

## Ports, adapters and dependencies

- **Input ports** are explicit Java interfaces. Group cohesive operations in one interface and an Application Service that implements it. Use simple parameters and return types where they convey the contract. Use command or result records when they clarify the use case.
- **Incoming adapters** translate HTTP or another entry point into calls to input ports. Bind and validate incoming DTOs, invoke the port and translate the outcome into the transport response. Keep business policy in the core.
- **Output ports** express what the core needs, such as storing a label or checking availability. Define focused contracts using core types. Keep Spring Data, JPA entities and external API types out of those contracts.
- **Outgoing adapters** implement output ports with the appropriate technical mechanism. Keep provider calls, persistence mapping and technical error translation at this boundary.

Runtime flow for a write:

```text
HTTP → Controller → Input Port / Application Service → Domain
                                  ↓
                              Output Port → JPA Adapter → PostgreSQL
```

At runtime the service calls the output port and Spring dispatches the call to its adapter. In Java source code the service depends on the interface declared inside Application. The adapter imports and implements that interface. Application depends inward on Domain, and Infrastructure depends inward on the core. Keep the dependency graph free of cycles.

## Persistence, DTOs and errors

- Separate business models from JPA entities. Map in the persistence adapter. Keep simple conversions inline. Add a mapper when the conversion has enough complexity or reuse to justify it.
- Reconstruct domain objects through domain APIs that preserve invariants. Keep lazy JPA associations and persistence entities inside Infrastructure.
- Validate request shape and types at the incoming boundary. Enforce business invariants in Domain regardless of the caller. Keep transport DTOs at the boundary and map them to use-case parameters or results.
- Express expected business failures through meaningful core exceptions or explicit outcomes. Map them to the approved HTTP error contract in the web adapter, using `@RestControllerAdvice` and `ProblemDetail` where appropriate. Translate known persistence failures into core outcomes only when the use case can act on them. Keep SQL details and stack traces out of responses.

## Spring wiring and transactions

Use constructor injection. Inject the input port into the controller and the output port into the Application Service. Standard Spring annotations such as `@Service`, `@Component` and `@Transactional` are sufficient for the usual wiring and transaction needs. Keep framework configuration outside Domain.

Define transaction boundaries at the use-case level. For operations that must succeed together, put `@Transactional` on the public Application Service method called through the Spring-managed bean. In standard proxy mode, a call from another method of the same instance does not start a new transactional boundary. By default, unchecked exceptions and `Error` trigger rollback. Decide explicitly how checked exceptions or returned failure outcomes affect the transaction.

Identify the writes that must commit together and the concurrency or retry behavior that matters to the use case. A flush can send SQL before commit. Verify durable effects from a separate transaction. Use database constraints when the database must enforce an invariant under concurrent requests.

## Tests by boundary

| Scope | What to verify |
| --- | --- |
| Domain unit test | Business behavior and invalid states in plain Java. |
| Application unit test | Use-case decisions and orchestration with a fake or mock output port. |
| Web adapter test | Request validation, port invocation, status and response mapping. Exercise security where the route requires it. |
| Persistence adapter integration test | JPA mapping and migrations against PostgreSQL, plus constraints and database-specific behavior where relevant. |
| Use-case integration test | Actual transaction boundaries, rollback and concurrent behavior when correctness depends on them. Reload durable state in a separate transaction. |

## Common mistakes

- Letting a controller bypass an input port or write through a Spring Data repository.
- Importing an adapter, HTTP DTO or JPA entity into Application.
- Moving aggregate behavior into a controller, mapper or persistence adapter.
- Relying on a transaction started by self-invocation or treating a flush as proof of commit.
- Adding one interface and implementation per method, mandatory mapper classes, generic repositories or speculative extension points.

## Example — Create a shelf label

This fictional operation accepts label text and stores a shelf label in PostgreSQL. Each file marker starts a separate Java source file under `example.labels`. Assume the Spring Boot application scans that base package and uses Spring Data JPA auto-configuration, a PostgreSQL datasource and Flyway.

### Domain and application

```java
// domain/model/ShelfLabel.java
package example.labels.domain.model;

import java.util.Objects;
import java.util.UUID;

public final class ShelfLabel {
    private final UUID id;
    private final String text;

    private ShelfLabel(UUID id, String text) {
        this.id = Objects.requireNonNull(id, "Label ID is required");
        if (text == null || text.isBlank() || text.length() > 60) {
            throw new IllegalArgumentException("Label text must contain 1 to 60 characters");
        }
        this.text = text;
    }

    public static ShelfLabel create(String text) {
        return new ShelfLabel(UUID.randomUUID(), text);
    }

    public UUID id() {
        return id;
    }

    public String text() {
        return text;
    }
}
```

```java
// application/port/in/ManageShelfLabels.java
package example.labels.application.port.in;

import java.util.UUID;

public interface ManageShelfLabels {
    UUID create(String text);
}
```

```java
// application/port/out/ShelfLabelStore.java
package example.labels.application.port.out;

import example.labels.domain.model.ShelfLabel;

public interface ShelfLabelStore {
    void insert(ShelfLabel label);
}
```

```java
// application/service/ShelfLabelService.java
package example.labels.application.service;

import example.labels.application.port.in.ManageShelfLabels;
import example.labels.application.port.out.ShelfLabelStore;
import example.labels.domain.model.ShelfLabel;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShelfLabelService implements ManageShelfLabels {
    private final ShelfLabelStore store;

    public ShelfLabelService(ShelfLabelStore store) {
        this.store = store;
    }

    @Override
    @Transactional
    public UUID create(String text) {
        ShelfLabel label = ShelfLabel.create(text);
        store.insert(label);
        return label.id();
    }
}
```

### Incoming adapter

```java
// infrastructure/adapter/in/web/ShelfLabelController.java
package example.labels.infrastructure.adapter.in.web;

import example.labels.application.port.in.ManageShelfLabels;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ShelfLabelController {
    private final ManageShelfLabels labels;

    public ShelfLabelController(ManageShelfLabels labels) {
        this.labels = labels;
    }

    @PostMapping("/shelf-labels")
    public ResponseEntity<CreatedShelfLabel> create(
            @Valid @RequestBody CreateShelfLabel request) {
        UUID id = labels.create(request.text());
        return ResponseEntity.created(URI.create("/shelf-labels/" + id))
                .body(new CreatedShelfLabel(id));
    }

    public record CreateShelfLabel(@NotBlank @Size(max = 60) String text) {}
    public record CreatedShelfLabel(UUID id) {}
}
```

### Outgoing adapter and PostgreSQL

```java
// infrastructure/adapter/out/persistence/ShelfLabelJpaEntity.java
package example.labels.infrastructure.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "shelf_labels")
public class ShelfLabelJpaEntity {
    @Id
    private UUID id;

    @Column(nullable = false, length = 60)
    private String text;

    protected ShelfLabelJpaEntity() {}

    ShelfLabelJpaEntity(UUID id, String text) {
        this.id = id;
        this.text = text;
    }
}
```

```java
// infrastructure/adapter/out/persistence/JpaShelfLabelAdapter.java
package example.labels.infrastructure.adapter.out.persistence;

import example.labels.application.port.out.ShelfLabelStore;
import example.labels.domain.model.ShelfLabel;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class JpaShelfLabelAdapter implements ShelfLabelStore {
    private final EntityManager entityManager;

    public JpaShelfLabelAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void insert(ShelfLabel label) {
        ShelfLabelJpaEntity entity = new ShelfLabelJpaEntity(label.id(), label.text());
        entityManager.persist(entity);
    }
}
```

Use this DDL in the example's Flyway migration.

```sql
CREATE TABLE shelf_labels (
    id uuid PRIMARY KEY,
    text varchar(60) NOT NULL
);
```

`POST /shelf-labels` with `{"text":"Aisle A"}` calls the input port. The service creates a `ShelfLabel` with a Java-generated UUID. The adapter copies that same UUID and the text into the JPA entity. It calls `persist` to insert the new entity with its assigned identifier. In this request flow, the transaction commits before the controller sends `201 Created` with that UUID. Invalid request bodies are rejected at the HTTP boundary, and the domain checks the invariant for all callers.
