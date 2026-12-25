# ProcureFlow

ProcureFlow is an individual educational project.

The approved backend is one deployable Spring Boot monolith using hexagonal
architecture throughout. Use Architecture First under `domain`, `application`
and `infrastructure`. Do not introduce Spring Modulith, hybrid Layered /
Hexagonal architecture or microservices. The backend uses Java 17, Maven and
PostgreSQL. The frontend uses Angular and PrimeNG.

## Context and sources

| Source | Purpose |
| --- | --- |
| `AGENTS.md` | Common workflow, responsibilities and approval rules |
| `docs/agents/` | Shared specialist responsibilities and platform comparison |
| `.codex/agents/` and `.agents/agents/` | Codex and Antigravity agent definitions |
| `.agents/skills/` | Technical methods and review criteria |
| `docs/architecture/` | Approved architecture, security and API contracts |
| `docs/development/` | Coding Standards, Testing Strategy, Definition of Done and Git Workflow |
| `docs/business-rules.md`, `docs/user-stories.md` and `docs/uml/` | Validated business requirements, acceptance criteria and models |
| `docs/design/` | Visual and interaction references |
| Jira | Backlog, dependencies and progress |

Read context in proportion to the task. Before implementation, read the
applicable [Coding Standards](docs/development/coding-standards.md) and approved
architecture. Before implementation or QA review, read the relevant sections
of the [Testing Strategy](docs/development/testing-strategy.md),
[Definition of Done](docs/development/definition-of-done.md) and
[Git Workflow](docs/development/git-workflow.md). Consult the Skills
and source documents that govern the affected behavior and interfaces.

Use current validated business sources for features, roles, workflows and
invariants. During the transition, report obsolete architectural guidance to
the Principal and follow the approved architecture stated above. Flag
unresolved business, architecture or contract decisions before implementing
the work that depends on them. Continue approved work whose prerequisites are met.

## Workflow and engineering

- Explain the proposed scope and approach. Obtain the project owner's explicit
  approval before modifying any file, including code, tests, documentation,
  configuration and Skills. Approval of a plan authorizes only the changes
  within its scope.
- Work in vertical slices around validated use cases. Order work by
  prerequisites, blockers and actual feature readiness. Jira sprints are
  indicative. Keep unfinished work visible across sprint boundaries.
- **Developer Level — Human-Readable Code.** Use conventional code, explicit
  names and straightforward control flow that an intermediate developer can
  explain, debug and maintain.
- **Pragmatic Engineering — Simplicity First.** Use the simplest design that
  preserves security, business correctness, data integrity and transaction
  guarantees. Apply SOLID and introduce abstractions for concrete needs.
  Add dependencies only with justification and explicit approval. Never
  hardcode credentials.
- Run the relevant checks and record what ran and its result. Distinguish
  findings from inspection and checks that were not run, with the reasons and
  remaining gaps.
- Work step by step. Explain the logic, request flow and important decisions
  in Moroccan Darija using Latin script. Use English for code and identifiers.

## Frontend design

Use [DESIGN.md](docs/design/DESIGN.md) to establish the current visual baseline.
Use only approved design artifacts for implementation, including approved
Figma references when accessible. The validated business rules, security design
and REST contracts govern behavior and permissions.

When a new screen, visual decision or changed interaction needs design work,
the Principal obtains a design proposal, delegating to the UI/UX Designer when
useful. The proposal covers layouts, components, actions by role and workflow
state, responsive behavior and accessibility. QA independently reviews
significant design proposals and artifacts. The Principal brings the proposal
and any findings to the owner for explicit approval before Frontend implements
the affected UI. If an approved design already covers the slice, reuse it
within the owner-approved implementation scope. Route design gaps and
proposed deviations through the Principal before implementing affected work.

## Orchestration and approvals

- **Principal** coordinates work, assigns files, owns shared changes, checks
  integration, follows up on findings and is the sole agent authorized to
  orchestrate Git operations that modify branches or history under the
  [Git Workflow](docs/development/git-workflow.md).
- **Architect** provides read-only design advice when an architectural question
  warrants it.
- **UI/UX Designer** proposes designs from validated requirements and produces
  design artifacts in authorized files under `docs/design/`. The Designer
  hands off design decisions and observable acceptance criteria to the Principal.
- **Backend and Frontend** implement approved tasks in their assigned files
  under `backend/` and `frontend/`, respectively. Frontend follows the approved
  design and verifies its behavior.
- **QA** independently reviews significant proposals, design artifacts and
  implementations. QA verifies frontend conformance to the approved design
  and validated functional requirements.
  QA gives findings and verification evidence to the Principal. Authorized
  checks may generate temporary build or test artifacts in designated output
  directories while leaving source, test, configuration and other tracked
  files intact.

For significant architectural decisions, obtain Architect's proposal and
QA's independent review. Resolve confirmed inconsistencies, then present the
proposal, trade-offs and findings to the project owner for explicit approval
before implementation.

The Principal delegates directly when a specialist adds concrete value.
Give specialists the assignment, relevant sources, approved scope and file
ownership explicitly. Parallelize implementation only
when tasks are independent, relevant API contracts are stable and file
assignments are clear and do not overlap. Specialists do not delegate.

Use `quality-review` for `PASS`, `INCOMPLETE` and `FAIL`. A task with a QA
verdict of `FAIL` or `INCOMPLETE` stays open. Resolve outstanding `BLOCKER` and
`MAJOR` findings and complete all mandatory checks before requesting final
validation. A QA `PASS` is a recommendation. The project owner gives explicit
final validation before ticket closure.

## Permissions and restrictions

Architect and QA are read-only. The UI/UX Designer may write only assigned
design artifacts under `docs/design/` after Principal authorization within
owner-approved scope. Backend and Frontend follow their assigned scope.
The Principal handles shared work
within the approved scope.

Git operations follow [docs/development/git-workflow.md](docs/development/git-workflow.md).
Only the Principal may execute Git operations that modify branches or history
(branch creation or switching, commits, pushes and merges). Specialists never
commit, push, merge, rebase or switch branches. Each task runs on a dedicated
branch created from up-to-date `develop`, with no direct development on `main`
or `develop` and no direct push to `main`. Once QA issues `PASS` and the
project owner gives explicit final validation for a task, that final validation
automatically authorizes the Principal to execute the planned Git closure
sequence for that task (Conventional Commit, push, `--no-ff` integration into
`develop` or Pull Request if enforced by GitHub, post-integration checks and
push of `develop`) without extra per-command confirmation. Deployments, Jira
changes, conflicts, unexpected divergence and any Git action outside that
closure sequence still require explicit human authorization.

Agent scope and approval rules are behavioral restrictions on both platforms.
Filesystem, sandbox and tool permissions are technical controls. Technical permission
does not grant approval for a business decision, architecture change or write
operation outside the approved scope.
