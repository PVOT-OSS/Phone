<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# ADR: Keep the Fork's Modules

- Status: **Accepted**
- Date: 2026-12-18

## Context

Phone is a fork of the LineageOS Dialer. Upstream is one large Java tree; Phone split it into
library modules by area (`:common`, `:telephony`, `:ui`, `:contacts`, `:data`, `:voicemail`,
`:calls`, `:incallui`) around `:app`. The app template's layout is `:app`, `:core:model`,
`:core:data` and `:feature:*`. Moving upstream classes into that layout would touch hundreds of
files and make every upstream change conflict.

## Decision

Keep Phone's modules and packages. Align the build logic, quality checks, CI, REUSE and the Kotlin
code PVOT added with the template. Upstream Java, XML and translations keep their style; Spotless
and detekt only see Kotlin, which is all PVOT code.

## Outcomes

### Positive Outcomes

- Upstream changes still apply to the same files.
- The build, checks and CI match every other PVOT app.

### Negative Outcomes

- The module names don't follow the template's `core`/`feature` scheme.
