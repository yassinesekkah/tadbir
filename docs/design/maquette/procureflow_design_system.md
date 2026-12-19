---
name: "ProcureFlow Enterprise"
description: "Light, minimalist, high-density enterprise procurement SaaS design system with petroleum-green actions, muted burnt-orange accents, and crisp 1px borders."
---

## Overview

ProcureFlow is a refined, light-mode enterprise procurement management SaaS designed for finance and purchasing teams. The interface prioritizes scanability, high information density without clutter, and calm visual restraint: a pure white main workspace (`#FFFFFF`), a very light cool-gray sidebar (`#F7F8FA`), neutral-gray navigation selection (`#E9EAEC`), deep petroleum-green primary actions (`#08695E`), and muted burnt-orange accents (`#C77B40`). No gradients, glassmorphism, decorative charts, or heavy shadows are used.

## Colors

The palette pairs high-legibility neutral surfaces with a deep petroleum-green primary action color and a muted burnt-orange secondary accent reserved for pending increases and draft states.

```yaml
colors:
  primary: "#08695E"
  on-primary: "#FFFFFF"
  primary-hover: "#06554C"
  selected-row: "#EAF3F0"
  accent: "#C77B40"
  accent-soft: "#FCF1E7"
  on-accent-soft: "#8F4E16"
  surface: "#FFFFFF"
  on-surface: "#202124"
  on-surface-muted: "#6B7280"
  sidebar: "#F7F8FA"
  nav-selected: "#E9EAEC"
  border: "#E5E7EB"
  border-subtle: "#F0F1F3"
  status-submitted: "#0D9488"
  status-submitted-bg: "#EFFAF8"
  status-submitted-text: "#08695E"
  status-submitted-border: "#CBE9E4"
  status-approved: "#2E9B56"
  status-approved-bg: "#EFFAF3"
  status-approved-text: "#1B6E3A"
  status-approved-border: "#CDEBD7"
  status-draft: "#C77B40"
  status-draft-bg: "#FCF1E7"
  status-draft-text: "#8F4E16"
  status-draft-border: "#F3D9C2"
```

## Typography

**Inter** is used exclusively across the entire interface. Hierarchy is achieved through restrained size steps (11px–20px) and weights `400` and `500` only. Font weights `700` and `800` are strictly avoided. Monetary amounts and table figures use `tabular-nums`.

```yaml
typography:
  kpi-value:
    fontFamily: "Inter"
    fontSize: 20px
    fontWeight: 500
    lineHeight: 26px
    letterSpacing: -0.2px
  page-title:
    fontFamily: "Inter"
    fontSize: 18px
    fontWeight: 500
    lineHeight: 24px
    letterSpacing: -0.2px
  panel-title:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 500
    lineHeight: 22px
    letterSpacing: -0.1px
  table-title:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
  table-amount:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
  table-body:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
  nav-item:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 400
    lineHeight: 18px
  nav-item-active:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
  button:
    fontFamily: "Inter"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
  kpi-label:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
  table-header:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
  reference:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
  badge:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
  caption:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 14px
```

## Layout & Spacing

Designed for a `1440 × 900` desktop viewport using a compact three-column master-detail shell beneath a single `48px` full-width topbar:
- **Left navigation sidebar**: `220px` fixed width (`#F7F8FA`), separated by a `1px` right border (`#E5E7EB`).
- **Central workspace**: flexible width (`#FFFFFF`), housing an `~88px` four-column KPI strip, compact tab navigation, `32px`-high filter toolbar, and a dense data table (`~42px` rows) showing 11 purchase requests cleanly.
- **Right contextual details panel**: `280px` fixed width (`#FFFFFF`), permanently visible and separated by a `1px` vertical border (`#E5E7EB`).

```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 20px
  2xl: 24px
```

## Elevation & Depth

Structure relies on crisp `1px` hairline borders (`#E5E7EB` and `#F0F1F3`) and subtle tonal surface contrast (`#FFFFFF` vs. `#F7F8FA` and `#EAF3F0`). Shadows are omitted or virtually invisible (`0 1px 2px rgba(0, 0, 0, 0.03)` at most on interactive controls).

## Shapes

Restrained corner radii keep the interface crisp and utilitarian: `6px` for filter inputs, buttons, and KPI cards; `4px` for compact pagination buttons and workspace selector items; `9999px` for status pills and user avatars.

```yaml
rounded:
  sm: 4px
  DEFAULT: 6px
  md: 8px
  full: 9999px
```

## Motion & Micro-interaction

Transitions are immediate and understated, restricted to `background-color`, `border-color`, `color`, and `opacity`. Nothing loops or animates purely for decoration.

```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  panel-transition:
    duration: 180ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
```

## Voice & Content Strategy

- **Language**: Professional French enterprise procurement copy in sentence case (`Demandes d'achat`, `À examiner`, `Examiner la demande`).
- **Numbers & Currency**: Space-separated thousands with `MAD` suffix (`23 000 MAD`, `143 600 MAD`, `+7 000 MAD`).
- **Dates**: French abbreviated month format (`20 janv. 2026`).
- **Do's and Don'ts**: Never use font weights `700` or `800`. Never use gradients, glassmorphism, or decorative charts. Never use orange or green for sidebar navigation selection.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Table** → `@components/table.html` — `table-standard`, `table-interactive`, `table-selectable`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
