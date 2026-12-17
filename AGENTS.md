<!--
SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
SPDX-FileCopyrightText: Thunderbird for Android contributors
SPDX-License-Identifier: Apache-2.0
-->

# Guide for coding agents

Rules for AI coding agents and automated tools working in this repository. AI-assisted changes are
accepted only when they follow these rules and meet the same bar as any other change.

## Before changing anything

- Read `README.md`, the code around the change and the decisions in `docs/adr/`.
- If the request is unclear, incomplete or conflicts with these rules, stop and ask. Don't guess.
- Change only the files the request needs. Follow the conventions of the file and module you touch;
  don't reformat, rename or "modernise" unrelated code.
- Don't change the module graph, the build logic or an architectural boundary unless asked. A
  decision that changes them gets an ADR (`docs/adr/0000-template.md`).

## Modules

```
:app → :feature:* → :core:* → library modules
```

- `:app` holds the `Application`, `MainActivity`, navigation and the DI root.
- `:core:model` is pure Kotlin: no Android, no other project modules.
- `:core:data` holds repositories and their Hilt bindings; add `:core:network`, `:core:database` or
  `:core:datastore` only when the app needs them.
- `:feature:<name>` modules never depend on each other; cross-feature navigation goes through
  routes owned by `:app`.
- App-agnostic libraries are flat modules with descriptive names (`:mms-pdu`, `:bluetooth`).
- Create a module only when two modules use it, it isolates a heavy dependency, or it holds pure
  logic worth fast JVM tests. No empty modules, no cycles.
- Packages go by feature, then by layer (`<base>.<feature>.ui`/`.data`/`.domain`). No app-wide
  `ui/`, `viewmodel/`, `repository/` or `utils/` packages.
- `api` only for types in a module's public signatures, otherwise `implementation`.
- Versions live only in `gradle/libs.versions.toml`. Module build files hold plugins, `namespace` and
  dependencies; everything else comes from the `pvot.*` convention plugins in `build-logic/`, which
  are shared by every PVOT app and change in the template first.

## Technology

Use these and nothing in their place:

- Kotlin for all new code.
- Jetpack Compose with [PvotLib](https://github.com/PVOT-OSS/PvotLib) components and theme. No new
  XML layouts, no raw Material components where PvotLib has one, no copied PvotLib code.
- Hilt with constructor injection; field injection only in classes the framework creates.
- Coroutines and Flow. No `GlobalScope`, no `runBlocking` outside tests, inject dispatchers.

## UI: MVI

Every screen is `XScreen`, `XViewModel`, `XEvent` and, when it has effects, `XEffect`:

- The ViewModel exposes one immutable `StateFlow<UiState<T>>` (PvotLib's `UiState`) or a screen
  state data class.
- The screen sends user input through `fun onEvent(event: XEvent)`; `XEvent` is a sealed interface.
- One-shot effects (navigation, snackbars) go through a `Channel<XEffect>` exposed as a `Flow`,
  never through the state.
- ViewModels hold no `Context`, `Activity` or `View`. Composables below the screen take state and
  lambdas, not ViewModels, and take a `modifier` when they emit UI.
- Strings, colours and sizes come from resources and the PvotLib theme. Meaningful images have a
  content description; touch targets are at least 48dp.

## Data

- Repositories are the single source of truth and map DTOs and entities to models. ViewModels map
  models to UI state.
- No disk, database, network or IPC work on the main thread.
- Expected failures are values the caller handles; programmer errors use `require`, `check` or
  `error`. Never swallow `CancellationException`, never catch `Throwable`.
- Shipped apps update in place: schema changes need a migration and a test, and preference keys,
  channel ids, component names, intent actions and file names stay stable.

## Tests

- Unit tests for new logic: ViewModels, reducers, mappers, parsers, repositories.
- Fakes over mocks: `FakeItemRepository`, not a mocking library.
- assertk for assertions, kotlinx-coroutines-test for coroutines, Turbine for flows.
- Arrange, act, assert. Name the object under test `testSubject`.
- Deterministic: no `Thread.sleep`, no real network, no order dependence.
- A bug fix comes with a test that fails without it.

## Code

- No comment unless the code can't say it: no restating, no changelog, no banners, no commented-out
  code, no `TODO` without an issue (`TODO(#123)`).
- No `!!`. `val` over `var`, the narrowest visibility, exhaustive `when` without `else`.
- One top-level public type per file, named after it.
- Every file carries the SPDX header of the files around it.

## Privacy

- No telemetry, analytics, ads, crash reporters or trackers.
- Never log personal data, credentials, tokens or content the user created, at any level.
- A change that adds a permission, sensor, storage, network use or third-party service updates
  `PrivacyPolicy.md` and the store listing in `fastlane/` in the same change.

## Security

- Every permission serves a user-visible feature. No `INTERNET` unless the app uses the network.
- Components aren't exported unless they must be; exported ones validate every input.
- `PendingIntent`s are immutable unless mutability is required.
- No secrets, keys or tokens in the repository. No custom cryptography.
- Treat intents, deep links, files and network data as untrusted.

## Done

A change is done when this passes with no new warnings from it:

```sh
./gradlew spotlessCheck detekt dependencyGuard :quality:konsist:test lintDebug testDebugUnitTest assembleDebug assembleRelease
reuse lint
```

`./gradlew spotlessApply` fixes formatting. detekt runs without a baseline: fix what it reports. A
`lint-baseline.xml` may hold an app's existing lint issues, never new ones. UI changes are checked on
a device or emulator in light and dark theme. If a check can't run, say which one and why.

## Commits

Follow the PVOT-OSS commit rules (`pvot-commits`):

- `git commit -s`, and an `Assisted-By: LLM` trailer directly above `Signed-off-by` for AI-assisted
  commits. No `Co-Authored-By` lines.
- One-line subject: the repository's prefix (see `git log`), then a capitalised imperative sentence
  without a trailing period. No body unless asked.
- Small commits with one concern each; stage paths explicitly.
- Don't push, open pull requests or rewrite pushed history unless asked.
