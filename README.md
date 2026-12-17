<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-License-Identifier: Apache-2.0
-->

# Phone

The PVOT-OSS dialer and in-call app, a fork of the LineageOS Dialer, with its screens rebuilt in
Jetpack Compose on [PvotLib](https://github.com/PVOT-OSS/PvotLib).

## Builds

| flavour | what |
|---|---|
| `user` | Installed like any app and set as the default phone app. No privileged permissions. |
| `system` | Built into the PVOT ROM as a privileged app: call recording and system settings. |

## Build and check

```sh
./gradlew spotlessCheck detekt dependencyGuard :quality:konsist:test lintUserDebug lintSystemDebug \
    testUserDebugUnitTest testSystemDebugUnitTest testDebugUnitTest assembleUserDebug assembleSystemDebug
reuse lint
```

CI runs the same. `./gradlew spotlessApply` formats the Kotlin and Gradle files. Release builds take
the key from `keystore.properties` (see `keystore.properties.example`) and fall back to the debug key.
A change to the release dependencies needs `./gradlew dependencyGuardBaseline` and the updated files
in `app/dependencies/`.

JDK 21 and the Android SDK are required. PvotLib comes from its Maven repository; a checkout in
`PvotLib/` is built from source instead.

Decisions are recorded in [`docs/adr/`](docs/adr); rules for coding agents are in
[`AGENTS.md`](AGENTS.md).
