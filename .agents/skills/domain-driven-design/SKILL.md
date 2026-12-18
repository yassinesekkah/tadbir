---
name: domain-driven-design
description: Model business behavior in pure Java using pragmatic Domain-Driven Design. Use when clarifying domain language, identity, value objects, invariants, state transitions, or aggregate boundaries.
---

# Pragmatic Domain-Driven Design

## Start with the business language

Build an **Ubiquitous Language** from the current validated business rules, user stories and acceptance criteria. Use the same terms in discussions, model names, methods and tests. For each use case, identify who acts, what changes, what must remain true and how the business describes a refusal. Surface ambiguous terms or conflicting rules before committing to a model.

This skill applies across the global hexagonal monolith. Keep Domain strictly Java, independent of Spring, Spring Modulith, JPA, HTTP, Application and Infrastructure. Keep domain models separate from JPA entities. Use the `hexagonal-architecture` skill for ports, adapters, mapping location and transaction wiring.

## Choose the smallest useful model

| Concept | When to use it | What it protects or clarifies |
| --- | --- | --- |
| **Entity** | The business tracks the same object across changes. | Give it a stable identity. A plan keeps its UUID when its contents or status change. Use a standard `UUID` when it expresses the identity clearly. |
| **Value Object** | A value has its own meaning, validity rules or operations. | Compare by value and keep it immutable. Validate it on construction. A Java record works well with immutable components. Copy mutable components defensively. |
| **Aggregate** | A business rule requires a set of data to remain consistent after every successful change. | Keep the smallest set of owned state needed to enforce that rule. An aggregate can consist of a single entity. |
| **Aggregate Root** | Other parts of the application need to change the aggregate. | Provide business methods on the root. Route changes to owned children through it and expose immutable views or copies of collections. |

A simple CRUD feature can use a small model with basic validation. Prefer constructors, explicit methods, ordinary Java types and standard collections. Add a factory or Domain Event only for a concrete need. Avoid generic domain abstractions, CQRS and Event Sourcing.

## Put rules where the state changes

An **invariant** is a condition that must hold for every valid instance. Enforce rules about one value at construction. Enforce rules over the aggregate in its root, including during reconstruction. Check preconditions before changing state so a refused operation leaves it intact.

Use methods named after business actions, such as `publish()`. Model an explicit state when available operations change with the lifecycle. Keep legal transitions in the methods that perform them and keep status setters private or omit them. Use the simplest representation that makes the rule clear.

For an expected refusal that callers handle routinely, return a specific outcome such as `FULL`. Use a meaningful exception when the operation must stop or construction would produce an invalid object. Add a dedicated exception type when callers need to distinguish that failure. Keep HTTP status codes and technical exceptions outside Domain. Application decides how a refusal affects the use case and its transaction.

## Draw consistency boundaries and assign service responsibilities

- **Aggregate relationships.** Reference an independent aggregate by its ID when the relationship needs identity alone. For example, a plan can reference independently managed artworks by UUID. Keep the plan's selections under its own control. Grow the aggregate only if a validated invariant requires shared ownership and consistency.
- **Domain Service.** Use a plain Java class for a named business rule that has no natural owner in an entity or value object. A rule comparing two independent plans may qualify. Pass the required domain facts to it. Keep a capacity check on the plan when the plan owns that capacity and its selections.
- **Application Service.** Load the required roots or facts through ports, coordinate the operation, invoke the domain behavior and persist the outcome. Set the transaction boundary for the use case. Domain defines what must stay consistent. Application and Infrastructure enforce the required atomicity and concurrency guarantees.
- **Cross-aggregate changes.** If a validated use case requires atomic writes across roots, make that transaction explicit. Reassess ownership if the same cross-root invariant repeatedly requires joint changes. Two requests can both pass the same in-memory check, so verify concurrent writes separately when the rule depends on current persisted state.

## Reconstruct valid domain objects

Have the persistence adapter map stored values to a validating constructor or a named reconstruction method. Restore the existing identity, state and owned data. Use creation logic for new instances and reconstruction logic for stored instances. Avoid replaying live actions such as `publish()` during a load. Reject inconsistent stored data explicitly and handle it at the persistence boundary. Use an approved migration when older data needs conversion.

## Example — Plan a fictional exhibition

A plan selects artwork by ID, has a maximum display capacity and can be published once it contains at least one artwork. A published plan cannot accept new artwork. These rules belong to this example only.

```java
// DisplayCapacity.java
package example.exhibition.domain.valueobject;

public record DisplayCapacity(int maximum) {
    public DisplayCapacity {
        if (maximum < 1) {
            throw new IllegalArgumentException("Display capacity must be positive");
        }
    }
}
```

```java
// ExhibitionPlan.java
package example.exhibition.domain.model;

import example.exhibition.domain.valueobject.DisplayCapacity;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class ExhibitionPlan {
    public enum Status { DRAFT, PUBLISHED }
    public enum AddArtworkResult { ADDED, ALREADY_SELECTED, FULL, PLAN_PUBLISHED }

    private final UUID id;
    private final DisplayCapacity capacity;
    private final Set<UUID> artworkIds;
    private Status status;

    private ExhibitionPlan(UUID id, DisplayCapacity capacity,
                           Set<UUID> artworkIds, Status status) {
        this.id = Objects.requireNonNull(id);
        this.capacity = Objects.requireNonNull(capacity);
        this.artworkIds = new HashSet<>(Set.copyOf(artworkIds));
        this.status = Objects.requireNonNull(status);
        if (this.artworkIds.size() > capacity.maximum()
                || (status == Status.PUBLISHED && this.artworkIds.isEmpty())) {
            throw new IllegalArgumentException("Inconsistent exhibition plan");
        }
    }

    public static ExhibitionPlan create(DisplayCapacity capacity) {
        return new ExhibitionPlan(UUID.randomUUID(), capacity, Set.of(), Status.DRAFT);
    }

    public static ExhibitionPlan restore(UUID id, DisplayCapacity capacity,
                                         Set<UUID> artworkIds, Status status) {
        return new ExhibitionPlan(id, capacity, artworkIds, status);
    }

    public AddArtworkResult addArtwork(UUID artworkId) {
        Objects.requireNonNull(artworkId);
        if (status == Status.PUBLISHED) {
            return AddArtworkResult.PLAN_PUBLISHED;
        }
        if (artworkIds.contains(artworkId)) {
            return AddArtworkResult.ALREADY_SELECTED;
        }
        if (artworkIds.size() >= capacity.maximum()) {
            return AddArtworkResult.FULL;
        }
        artworkIds.add(artworkId);
        return AddArtworkResult.ADDED;
    }

    public void publish() {
        if (status != Status.DRAFT || artworkIds.isEmpty()) {
            throw new IllegalStateException("Only a draft with artwork can be published");
        }
        status = Status.PUBLISHED;
    }

    public UUID id() { return id; }
    public DisplayCapacity capacity() { return capacity; }
    public Status status() { return status; }
    public Set<UUID> artworkIds() { return Set.copyOf(artworkIds); }
}
```

`DisplayCapacity` validates one value. `ExhibitionPlan` owns the state and its transitions. A repeated selection returns `ALREADY_SELECTED` without consuming capacity. Reconstruction keeps the stored UUID and status, while running the same state validation for every restored plan.

## Test domain behavior in plain Java

Instantiate the domain objects directly and assert observable results and state. For the example, cover:

- Capacity below one is rejected.
- A selection reaching capacity succeeds. A later selection returns `FULL` and leaves the artwork IDs unchanged.
- Repeating an existing selection returns `ALREADY_SELECTED`, even at capacity.
- Publishing an empty draft fails and leaves it in `DRAFT`. Publishing a draft with artwork succeeds, and subsequent additions are refused.
- Reconstruction preserves the existing UUID and state. It rejects an over-capacity selection or an empty published plan.
- Changes to the original set passed to `restore()` cannot mutate the plan, and the returned selection cannot mutate it either.

Use separate integration tests for mapping, rollback and concurrent writes. The domain tests should run without Spring or a database.
