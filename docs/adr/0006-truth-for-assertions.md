<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# ADR: Truth for Assertions

- Status: **Accepted**
- Date: 2026-12-18

## Context

The template's tests use assertk. Phone's 867 unit tests use Truth, with Robolectric and Roborazzi.

## Decision

Keep Truth as the only assertion library, for new tests too.

## Outcomes

### Positive Outcomes

- One assertion style in the whole test suite.

### Negative Outcomes

- Tests read differently from those in apps made from the template.
