---
name: quality-review
description: Review ProcureFlow backend and frontend changes against validated requirements, architecture, security, maintainability, and test evidence.
---

# Pragmatic Quality Review

## Establish the review scope

Read the current validated requirements, acceptance criteria, Coding Standards, Testing Strategy and Definition of Done. Consult the approved architecture, API contracts or UI guidelines relevant to the change.

Trace the affected paths from the entry point to the observable outcome. Review the surrounding code when it can change that outcome. Flag ambiguous or conflicting requirements for clarification. Base findings on approved requirements and verified behavior.

Flag outdated verification instructions that conflict with the approved architecture. Use existing checks and source inspection where they provide adequate evidence. Any new verification tool or dependency needs a concrete justification and approval.

## Backend architecture

Use the `hexagonal-architecture` skill as the technical reference. Verify the affected backend paths against these checks.

- **Organization** — One Spring Boot monolith with hexagonal architecture throughout, organized Architecture First under `domain`, `application` and `infrastructure`.
- **Responsibilities** — Domain is pure Java and owns business behavior. Application orchestrates use cases. Infrastructure handles transport, persistence, technical mapping and wiring.
- **Ports** — Incoming adapters invoke explicit Java input-port interfaces. Application depends on output ports that express the core's needs and expose no technical implementation types. Outgoing adapters implement those ports.
- **Dependencies** — Trace source imports and calls for cycles, outward dependencies from the core and bypasses such as a controller calling a persistence adapter or repository directly.
- **Persistence separation** — Domain models and JPA entities are separate. JPA types stay inside Infrastructure.

## Business correctness and security

- Trace each applicable acceptance criterion to an observable outcome. Check valid and invalid transitions, boundary values, expected refusals and unwanted side effects. Flag functionality outside the approved scope.
- Use the `domain-driven-design` skill to check that aggregate roots protect invariants and that callers cannot bypass them by changing state or owned children directly.
- Verify authentication and server-side authorization where applicable, including role checks, resource ownership and access scope for direct requests and lists. Check frontend permissions for correct UX.
- Verify input validation at entry points and business validation in the core. Check that errors, logs and client responses expose no secrets or sensitive internals.

## Persistence and transactions

- Check that mapping preserves identity, required data and invariants in both directions where applicable. Verify that database constraints protect the required integrity rules.
- Locate the use-case transaction boundary. Check which writes must commit together, what happens on business refusal or technical failure, and whether rollback and audit behavior satisfy the validated requirements.
- Check concurrent updates, retries and duplicate effects where relevant. For commit or rollback evidence, let the use case reach its transaction boundary and verify durable state from a separate transaction. A flush alone does not establish a commit.

## Frontend

- Review Angular components, services and state against the approved frontend architecture. Check that PrimeNG components fit the interaction and follow the project's design conventions.
- Follow the REST contract for request and response shapes, validation, permissions and error handling. Check loading, empty, success and failure states where relevant.
- Review form labels, validation messages, submission behavior and preservation of user input after a recoverable error. Check desktop and mobile layouts, keyboard operation, focus management and accessible names or announcements where applicable.

## Readability and simplicity

Check whether an intermediate developer can locate the business logic, follow the request and maintain the change. Look for explicit names, coherent responsibilities, straightforward control flow and duplicated rules that can drift.

For every important abstraction, identify the concrete problem it solves and compare it with a simpler design. Recommend a change when the simpler design preserves correctness, security, data integrity and the approved boundaries. Apply SOLID and design patterns where they solve an observed problem.

## Test evidence

Choose checks based on acceptance criteria and risk. Verify coverage of successful operations, invalid input, boundaries and failure paths as applicable.

| Scope | Evidence to look for |
| --- | --- |
| Domain and Application | Unit tests of invariants, transitions, business outcomes and use-case orchestration. |
| Backend adapters | Integration tests of HTTP contracts, validation, mapping and persistence. Use PostgreSQL when correctness depends on its behavior. |
| Security and consistency | Tests of denied access, ownership, rollback, concurrency and duplicate effects where relevant. |
| Frontend | Focused component, form or service tests for observable behavior and REST integration. Use E2E for significant workflows that need the integrated system. |

Apply the relevant Testing Strategy and Definition of Done criteria, including mandatory checks. Record a skipped or unavailable verification with its reason and the evidence still needed.

## Findings and verdict

| Severity | Meaning |
| --- | --- |
| `BLOCKER` | Critical defect that prevents validation, such as a violation of a critical invariant, security rule or data integrity requirement. |
| `MAJOR` | Significant defect that requires correction. |
| `MINOR` | Limited defect to address according to its impact and relevance. |
| `SUGGESTION` | Optional improvement with a concrete benefit. |

For each finding, give the severity, file and location, observed problem, concrete impact, recommended correction and a check that would confirm the correction. Cite the applicable requirement or architectural decision. Include a reproducible scenario when it helps establish the finding.

Distinguish confirmed findings from potential risks. Report the verdict and keep evidence explicit.

- PASS: No unresolved BLOCKER or MAJOR findings, and all mandatory verification checks have passed.
- INCOMPLETE: Mandatory verification evidence is missing, with no confirmed blocking defect or failed mandatory check.
- FAIL: At least one unresolved BLOCKER or MAJOR finding, or a failed mandatory verification check.

A QA PASS is a recommendation and does not replace explicit human validation.

- **Executed** — Name each relevant check that actually ran and report its result.
- **Inspected** — State what the code or configuration supports by inspection.
- **Not executed** — State why the check did not run and what remains unverified.

Report only findings supported by evidence. When there are no confirmed defects, state that and list any remaining verification gaps.
