# ProcureFlow agents

[AGENTS.md](../../AGENTS.md) governs approvals and delegation. Both platforms
use these role documents. Each platform definition tells the specialist to
read its role document and AGENTS.md before acting.

| Role | Shared instructions | Codex | Antigravity |
| --- | --- | --- | --- |
| Architect | [Role](architect.md) | [TOML](../../.codex/agents/architect.toml) | [Markdown](../../.agents/agents/architect.md) |
| Backend | [Role](backend.md) | [TOML](../../.codex/agents/backend.toml) | [Markdown](../../.agents/agents/backend.md) |
| Frontend | [Role](frontend.md) | [TOML](../../.codex/agents/frontend.toml) | [Markdown](../../.agents/agents/frontend.md) |
| QA | [Role](qa.md) | [TOML](../../.codex/agents/qa.toml) | [Markdown](../../.agents/agents/qa.md) |
| UI/UX Designer | [Role](ui-ux-designer.md) | [TOML](../../.codex/agents/ui-ux-designer.toml) | [Markdown](../../.agents/agents/ui-ux-designer.md) |

## Permissions and capabilities

- **Assignment and approvals.** The Principal delegates directly when it adds
  value. Include source locations, assigned paths and explicit owner approval
  for any writes. Antigravity subagents start with a fresh conversation, so
  pass the approval and scope in the assignment. The Antigravity definitions
  enable delegated use and disable primary-agent selection.
- **Codex.** The existing [project config](../../.codex/config.toml) uses
  workspace-write, on-request approval with the user as reviewer,
  `max_depth = 1`, and `max_threads = 4`. The runtime governs tool access.
  Architect and QA stay read-only. QA may run authorized checks compatible
  with read-only review, including checks that produce temporary outputs in
  designated directories.
- **Antigravity.** Architect and QA receive file reading and parent messaging.
  Backend, Frontend and UI/UX Designer also receive file editing, file writing
  and sandbox command execution. Their assigned directories and owner approval
  remain project policy. The tool allowlists grant capabilities at tool level.
  The local Antigravity permission preset and sandbox control actual filesystem
  access. The Principal applies the same one-level delegation and four-thread
  ceiling in Antigravity.
- **Git governance.** Both platforms follow the mandatory
  [Git Workflow](../development/git-workflow.md). Only the Principal executes
  Git operations that modify branches or history (`feature/*`, `fix/*`,
  `chore/*`, Conventional Commits, `--no-ff` integration into `develop`,
  pushes). Specialists never commit, push, merge, rebase or switch branches.
  Final human validation of a QA-`PASS` task automatically authorizes the
  Principal to execute that task's Git closure sequence. In Antigravity, the
  Principal supplies `git status`, `git diff` and test outputs to QA before
  integration. Never run Codex and Antigravity concurrently in write mode on
  the same working tree.
- **Evidence and integrations.** Antigravity specialists declare explicit tool
  lists and no MCP servers. Verify effective tool exposure in the installed
  client. QA asks the Principal to arrange execution when independent review
  needs runtime evidence.
  The Designer or Frontend asks the Principal for approved Figma exports or
  browser evidence when needed. Both platforms use the same checked-in skills
  and supporting resources through their role instructions.

## Runtime verification

In a local Antigravity session, confirm discovery of all five specialists and
run a read-only delegation smoke check with a known repository file. Confirm
effective tool allowlists, MCP inheritance, protected paths and permission
prompts in the installed version before delegating write work. In Codex, confirm
that a freshly loaded agent reads the shared role document and observes its
assigned scope. Use existing files for discovery checks.

Official references: [Custom subagents](https://antigravity.google/docs/subagents/) and
[permissions](https://antigravity.google/docs/permissions/).
