<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# ADR: Target SDK 37 and No Debug Suffix

- Status: **Accepted**
- Date: 2026-12-18

## Context

The template's convention plugin targets SDK 36 and its debug build adds `.dev` to the application
ID. Phone already targets SDK 37 for the Android 17 calling APIs it uses, and its debug-only fake
carrier, the device tests and the test tools all address the package `org.prauga.phone`.

## Decision

`:app` overrides `targetSdk` to 37. The debug build keeps the release application ID.

## Outcomes

### Positive Outcomes

- Behaviour on Android 17 doesn't change, and the device tests keep working.

### Negative Outcomes

- A debug build replaces an installed release build of Phone on the same device.
