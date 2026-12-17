<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# ADR: View Models Keep the Application for Now

- Status: **Proposed**
- Date: 2026-12-18

## Context

The coding standard says a ViewModel holds no `Context`. Phone's five ViewModels (call history,
call details, contacts, quick dial and call statistics) extend `AndroidViewModel`: they use the
application for content observers, permission checks, the contact lookup cache and the row
resolver. Moving all of that behind repositories is a large change to the busiest screens.

## Decision

Leave them as they are until each screen is reworked on its own, with tests and a device check.
New ViewModels take their data through constructor parameters and hold no `Context`. The Konsist
rule that enforces this is added with the last of the five.

## Outcomes

### Positive Outcomes

- No risky rewrite of the call history screens during the quality-tool work.

### Negative Outcomes

- Five ViewModels break the standard until they are reworked.
