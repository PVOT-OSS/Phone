<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# ADR: Baselines for Existing Findings

- Status: **Proposed**
- Date: 2026-12-18

## Context

Lint, with `checkDependencies`, and detekt found issues that predate the quality checks: upstream
lint issues in every module, and detekt findings in the Kotlin screens and view models (long and
complex composables, return counts, magic numbers, unstable collection parameters). Fixing the
structural ones means splitting large screens, which risks visible regressions.

## Decision

Record the existing findings in `lint-baseline.xml` and `detekt-baseline.xml` per module. New code
never goes into a baseline; the baselines only shrink, as code around them is changed.

## Outcomes

### Positive Outcomes

- The checks fail on every new issue from now on.

### Negative Outcomes

- Old issues stay until someone works on that code.
