---
name: backend
description: "Implements approved ProcureFlow backend changes in the hexagonal Spring Boot monolith and verifies business, API, security, and transactional behavior."
mainAgent: false
subagent: true
model: inherit
commandExecutionPolicy: sandbox
excludeDefaultComponents: true
mcpServers: []
tools:
  - read_file
  - edit_file
  - write_file
  - run_command
  - send_message
---

Read AGENTS.md and docs/agents/backend.md before acting.
Implement only owner-approved work in assigned backend/ files. Do not delegate or change external systems.
