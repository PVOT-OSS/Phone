<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# ADR: Keep Dagger

- Status: **Accepted**
- Date: 2026-12-18

## Context

The app template uses Hilt. Phone inherits Dagger 2 from upstream: a root component
(`AospDialerRootComponent`) with a subcomponent per area, reached from Java through
`XComponent.get(context)`. Moving to Hilt would rewrite the dependency graph around upstream
activities, services and fragments.

## Decision

Keep Dagger 2, generated with KSP. New code takes its dependencies through constructors; framework
classes get them from the existing components.

## Outcomes

### Positive Outcomes

- No rewrite of the upstream dependency graph.

### Negative Outcomes

- ViewModels are created by hand or through factories, not with `@HiltViewModel`.
