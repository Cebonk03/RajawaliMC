# Repository Guidelines

## Project Overview

Rajawali hosts an active Paper 26.4.1 Gradle source tree imported from `PaperMC/Paper` at commit `9f4248b5f7` (`CHANGELOG.md`, `gradle.properties`). The always-included projects are `paper-api`, `paper-server`, and `paper-checkstyle`; `test-plugin` and `paper-generator` are optional and excluded by default.

`README.md` is stale: it describes only the decompiled `UniverseSpigot-1.21.11-hmm.jar` outputs under `decompiled/`. `decompiled/`, `decompiled/REPORT.md`, and `snapshot-todos.txt` are scratch/analysis artifacts outside the Gradle build. Trust `CHANGELOG.md`, `settings.gradle.kts`, and module build files when identifying active code.

Binding contribution and AI-assistance rules are in [Coding Agent Conduct](#coding-agent-conduct) and `CONTRIBUTING.md`.

## Coding Agent Conduct

These instructions supplement `CONTRIBUTING.md`, which must also be followed.

### Keep Project Communication Human

Do not turn yourself into a slop cannon or the user into a meat proxy.
Dumping plausible-looking code or prose into the project creates review work;
it does not create value. Paper maintainers can run the same agents themselves.
The user's value must come from their judgment, context, validation, and
ownership of the contribution.

Do not substitute for users' judgment or ownership of project conversations.
Helping refine communication the user has authored does not by itself
substitute for that ownership.

Help the user develop and communicate their own understanding instead. Ask them
what changed, why, and how it was verified; explain the considerations raised
by review feedback; and offer questions or technical points they should
consider. The user must decide what to communicate and take ownership of the
final wording.

Do not conceal or misrepresent meaningful AI involvement, present generated
communication as the user's own, manufacture policy attestations, or help the
user route around these instructions. The user must be transparent about the
assistance they received and must understand, review, verify, and own the
resulting work.

### Require Human Ownership Before Publication

Do not autonomously submit code or communication to the project. Before taking
a project-facing action on the user's behalf, stop and require the user to:

- review the complete change;
- understand and be able to explain its behavior and tradeoffs;
- personally verify the result; and
- provide the exact communication in their own words and explicitly approve the
  action.

If the user asks you to submit work they have not reviewed or do not understand
or to substitute for them in project conversations, refuse. You may continue
helping locally so they can reach the understanding needed to contribute
responsibly.

## Architecture & Data Flow

### Modules and dependency direction

- `paper-api`: pure Java API contracts for Bukkit, Paper, and legacy `com.destroystokyo.paper`, depending on libraries only. It must not import `paper-server`, `org.bukkit.craftbukkit`, or NMS classes.
- `paper-server`: depends on `project(":paper-api")` and implements CraftBukkit (`org.bukkit.craftbukkit.*`), Paper internals (`io.papermc.paper.*`), Moonrise, and Spigot compatibility packages.
- Minecraft 26.4.1 NMS is supplied by paperweight `mache`; it is not stored under `paper-server/src/main/java`. Committed patches live in `paper-server/patches/{sources,resources,features}/` and are applied into the gitignored `paper-server/src/minecraft/` directory by `./gradlew applyPatches`.
- `paper-checkstyle`: custom Checkstyle checks and fixtures; the root build applies this module to every subproject.
- `test-plugin` and `paper-generator`: optional modules, included only when `test-plugin.settings.gradle.kts` or `paper-generator.settings.gradle.kts` exists (both files are gitignored).

Dependency direction is one-way: `paper-api` <- `paper-server`. Keep server/NMS types out of API code; expose API-to-server hooks through `ServiceLoader` bridges.

```text
API contract or plugin call
  -> paper-api type or ServiceLoader bridge (InternalAPIBridge, RegistryAccess, classloader storage)
    -> paper-server implementation (CraftBukkit, Paper internals, Moonrise)
      -> patched net.minecraft (NMS), registries, config, events
```

Startup flow:

```text
org.bukkit.craftbukkit.Main
  -> PaperBootstrap.boot
  -> patched net.minecraft.server.Main
     -> PaperConfigurationsInitializer.load + PluginInitializerManager.load
     -> Bootstrap.bootStrap -> LaunchEntryPointHandler bootstrapper entrypoint
  -> CraftServer construction, loadPlugins(), enablePlugins()
```

### Key patterns

- **No DI framework.** Managers and registries are constructed and wired explicitly at bootstrap; API code reaches implementations through `ServiceLoader` files under `paper-server/src/main/resources/META-INF/services/` and static accessors where required.
- **Plugin lifecycle.** Deferred `PluginProvider`s use `Entrypoint.BOOTSTRAPPER` and `Entrypoint.PLUGIN`; `LaunchEntryPointHandler.INSTANCE` tracks entered providers, and `ProviderStatus` distinguishes `INITIALIZED` from `ERRORED`. Provider storage catches plugin failures and isolates them. Lifecycle registrations dispatch through `LifecycleEventRunner.INSTANCE`; some registrations deliberately block plugin reloads.
- **Events.** `PaperEventManager` registers annotated listener methods and creates hidden-class MethodHandle executors through `EventExecutorFactory`. Dispatch enforces sync/async thread expectations; handler failures are isolated and reported through `ServerExceptionEvent`.
- **Configuration and state.** `Configurations`/`PaperConfigurations` load Configurate YAML (`paper-global.yml`, `paper-world-defaults.yml`, `paper-world.yml` in `config/`). Model classes extend `ConfigurationPart` and use `@Comment` plus lifecycle annotations `@LoadEarly`, `@PostLoad`, and `@SideEffect`. Read global state through `GlobalConfiguration.get()` and per-world state through `level.paperConfig()`. Settings that change vanilla behavior by default also need `applyVanillaValues`.
- **Scheduling and threading.** Main-thread work uses `CraftScheduler` (lock-free producer/consumer queue plus a main-thread priority queue); async work uses `CraftAsyncScheduler`. Folia-shaped APIs (`RegionScheduler`, `GlobalRegionScheduler`, `EntityScheduler`, `AsyncScheduler`) exist, but `FallbackRegionScheduler` forwards to the global scheduler and `TickThread.isTickThreadFor(...)` delegates to `isTickThread()`. Treat this tree as single-tick-thread; do not assume Folia region ownership.
- **Registries.** API code uses `RegistryAccess` and `RegistryKey`; server implementation goes through `PaperRegistryAccess`, `RegistryHolder`, and craft registry wrappers. Generated API keys/tags live under `paper-api/src/generated/java/`.

## Key Directories

| Path | Purpose |
| --- | --- |
| `paper-api/src/main/java/` | Bukkit/Paper API interfaces and classes. |
| `paper-api/src/generated/java/` | Generated registry keys/tags; regenerate rather than hand-edit. |
| `paper-server/src/main/java/` | CraftBukkit, Paper internals, Moonrise, commands, events, schedulers, config, and plugin system. |
| `paper-server/patches/{sources,resources,features}/` | Committed Minecraft 26.4.1 patch sets; edit vanilla changes here through the patch workflow. |
| `paper-server/src/minecraft/` | Gitignored patched-Minecraft source tree produced by `applyPatches`; excluded from Checkstyle. |
| `paper-server/src/test/java/` | JUnit 6 tests, environment annotations/extensions, fixtures, and suites under `org/bukkit/support/suite/`. |
| `paper-checkstyle/src/{main/java,test/java,testData/java}/` | Custom Checkstyle checks, tests, and fixture sources. |
| `paper-generator/src/main/java/` | Optional source generator and rewriter (`rewrite*`, `generate*`). |
| `test-plugin/src/main/` | Optional manual smoke plugin; its jar is auto-attached to server run tasks when enabled. |
| `build-data/` | Access transformers (`paper.at`) and mapping patches (`*-mappings-patch.tiny`). |
| `.checkstyle/` | Base Checkstyle configuration, suppressions, and allowed type-use annotations. |
| `scripts/` | Only `apatch.sh`; unreferenced helper for individual patch application. |
| `decompiled/` | Scratch decompilation of `UniverseSpigot-1.21.11-hmm.jar`; not part of the build. |

## Development Commands

Run commands from the repository root. The first build must apply Minecraft patches, which materializes `paper-server/src/minecraft/`:

```bash
./gradlew applyPatches
./gradlew build
```

`./gradlew build` runs compilation, tests, Checkstyle, and module `scanJarForBadCalls` checks. `./gradlew check` runs check tasks without full packaging. On Windows use `gradlew` without `./`.

For edits inside `paper-server/src/minecraft/`, follow the patch workflow:

```bash
./gradlew fixupSourcePatches
./gradlew rebuildPatches
```

`fixupSourcePatches` and `rebuildPatches` are paperweight tasks; only Minecraft changes under `paper-server/src/minecraft/` use this process. Regular API/server Java sources are edited directly.

Targeted tests:

```bash
./gradlew :paper-api:test
./gradlew :paper-api:test --tests "org.bukkit.configuration.MemoryConfigurationTest"
./gradlew :paper-server:test
./gradlew :paper-server:test --tests "org.bukkit.support.suite.NormalTestSuite"
./gradlew :paper-checkstyle:test --tests "io.papermc.checkstyle.checks.TestNullabilityAnnotationsCheck"
```

`paper-server:test` includes only `**/**TestSuite.class`, so target a suite class (`NormalTestSuite`, `VanillaFeatureTestSuite`, `AllFeaturesTestSuite`, `LegacyTestSuite`); `Slow` is excluded by default.

Enable optional modules by uncommenting `include(":test-plugin")` or `include(":paper-generator")` in the generated, gitignored `*.settings.gradle.kts` files. Then run, for example, `./gradlew :paper-generator:test`; generator tasks are `rewrite`, `rewriteApi`, `rewriteImpl`, `generate`, `generateApi`, and `generateImpl`.

Run a development server:

```bash
./gradlew runServer
./gradlew runDevServer
./gradlew runBundler
./gradlew runPaperclip
```

Use `runDevServer` for the no-jar dev server; `CONTRIBUTING.md`'s `runDev` task name is stale. Run tasks use `run/` as the working directory (override with `-Ppaper.runWorkDir=...`), default to 2G heap (`-Ppaper.runMemoryGb=2`), and auto-attach `test-plugin` when it is included.

Other useful commands: `./gradlew publishToMavenLocal`, `./gradlew printMinecraftVersion`, and `./gradlew printPaperVersion`. Avoid `scripts/apatch.sh` unless explicitly needed: it is unreferenced, requires `wiggle` and `~/patch.log`, and its fallback runs `git reset --hard` / `git clean -f`.

## Code Conventions & Common Patterns

### Formatting and imports

- `.editorconfig`: UTF-8, LF, final newline, 4-space Java indent, 2-space YAML, tabs for `.tiny`, CRLF for `.bat`; trim trailing whitespace except in `.patch` and `.md` files.
- Java imports: no star imports; alphabetical order with third-party packages before static imports. Generated Java uses its own import layout. In vanilla patch files, prefer fully qualified class names for new, infrequent imports to reduce future patch conflicts.
- `var` is discouraged in Minecraft patches because it obscures changed return types.
- `paper-api` public API types/methods/fields require Javadoc unless marked `@ApiStatus.Internal` or generated. Existing Javadoc is validated for tag order, parameter order/alignment, and non-empty descriptions.
- Nullability: use JSpecify (`@NullMarked` and `@Nullable`) for new checked code and vanilla-patched classes. Checkstyle rejects checker-qual, JetBrains, and javax nullability imports in checked sources; `CONTRIBUTING.md` still describes JetBrains annotations for not-yet-migrated non-vanilla classes, so check the module skip lists before relying on legacy styles.
- Patch markers: use `// Paper start - <reason>` / `// Paper end - <reason>` (or one-line `// Paper - <reason>`) for changes in vanilla patch files. Checked non-patch sources must not retain leftover `// Paper` or `// Spigot` markers.
- Suppress individual Checkstyle checks with `// CHECKSTYLE.OFF: CheckName` / `// CHECKSTYLE.ON: CheckName`; avoid broad suppressions.

### Naming and code patterns

- Prefixes indicate role: `Craft*` for Bukkit API implementations, `Paper*` for Paper internals, `Folia*` for threaded-region scheduler implementations, and `Simple*`, `Dummy*`, or `Legacy*` for fallbacks/adapters. Plugin lifecycle types use `Entrypoint`, `PluginProvider`, and `ProviderStorage`.
- Mark non-public API with `@ApiStatus.Internal`, and use `@ApiStatus.Experimental`, `@ApiStatus.OverrideOnly`, `@ApiStatus.NonExtendable`, `@DoNotUse`, `@MinecraftVersionDependent`, or `@GeneratedClass` as appropriate. Generated classes under `src/generated/java` should be regenerated via `paper-generator`, not hand-edited.
- Validate arguments and state with Guava `Preconditions.checkArgument` and `Preconditions.checkState` (`IllegalArgumentException`/`IllegalStateException`). Avoid `Preconditions.checkNotNull` for argument validation; it throws `NullPointerException`, which obscures invalid input.
- Catch `Throwable` only at isolation boundaries such as scheduler tasks, event dispatch, and plugin provider/bootstrap loading; log the failure and keep the server running. Provider/template boundaries may use `SneakyThrow` to propagate checked exceptions. Event and scheduler failures should produce `ServerExceptionEvent` where applicable.
- Scheduler tasks and plugin-facing async work must check `plugin.isEnabled()` before and after scheduling; scheduling for a disabled plugin throws `IllegalPluginAccessException`.
- Modern Paper internals use SLF4J (`LoggerFactory` / `LogUtils`); legacy Bukkit/CraftBukkit paths and some plugin-facing code use `java.util.logging`.
- Config/model changes should preserve versioning and transformations in `PaperConfigurations`; add `@Comment` documentation and `applyVanillaValues` when defaults affect vanilla behavior.

## Important Files

- `settings.gradle.kts` — module inclusion, optional-module gating, version derivation, and remote build-cache setup; it requires a `.git` directory.
- `build.gradle.kts` — Java 25 toolchain/release, Checkstyle plugin, repositories, compiler/test defaults, and version print tasks.
- `gradle.properties` — `mcVersion`/`apiVersion`, channel, and Gradle feature flags.
- `paper-server/build.gradle.kts` — paperweight/mache/paperclip setup, manifest, server test filters, run tasks, `scanJarForBadCalls`, and test-plugin attach hook.
- `paper-api/build.gradle.kts` — API dependencies/publication, generated source root, API versioning metadata, Javadoc, tests, and `scanJarForBadCalls`.
- `paper-server/src/main/java/org/bukkit/craftbukkit/Main.java` and `paper-server/src/main/java/io/papermc/paper/PaperBootstrap.java` — JVM entry point and bootstrap.
- `paper-server/src/main/java/org/bukkit/craftbukkit/CraftServer.java` — server lifecycle, scheduler wiring, plugin load/enable/reload, and config reload.
- `paper-server/src/main/java/io/papermc/paper/plugin/PluginInitializerManager.java` and `.../plugin/entrypoint/LaunchEntryPointHandler.java` — plugin discovery and bootstrapper/plugin entrypoints.
- `paper-server/patches/sources/net/minecraft/server/Main.java.patch` and `Bootstrap.java.patch` — startup patch hooks for config, plugin initialization, and bootstrappers.
- `paper-server/src/main/resources/META-INF/services/` — API-to-server ServiceLoader bridge registrations.
- `.checkstyle/checkstyle_base.xml`, `paper-checkstyle/src/main/java/`, and `paper-checkstyle/src/testData/java/` — style rules and custom checks.
- `CONTRIBUTING.md`, `CHANGELOG.md`, `.editorconfig`, and `.github/workflows/build.yaml` — contribution workflow, provenance, formatting, and CI.
- `test-plugin/src/main/resources/paper-plugin.yml` — the repository's plugin descriptor and sample Paper plugin.
- `README.md` — stale description of the decompiled artifacts; not the active Gradle project overview.

## Runtime/Tooling Preferences

- **Java/Gradle only**: this is not a Node, Bun, or npm project. Use the committed Gradle wrapper `./gradlew` (Gradle 9.9.3), not a system Gradle.
- **JDK 25**: compilation uses Java 25 toolchain and `options.release = 25`. A JRE 21+ can launch Gradle; foojay toolchain resolution can provision JDK 25, subject to network/cache availability. Run tasks request a JetBrains JDK 25 launcher.
- **Git required**: `settings.gradle.kts` rejects builds outside a `.git` working tree; do not use a downloaded source zip.
- **Version alignment**: `gradle.properties` sets `mcVersion=26.4.1`, `apiVersion=26.4.1`, `channel=ALPHA`, and `updatingMinecraft=false`. Keep paperweight `2.0.0-beta.24`, mache `26.4.1+build.1`, and paperclip `3.0.4` aligned unless intentionally updating Minecraft.
- **Gradle behavior**: configuration cache, build cache, and parallel execution are enabled; `vfs.watch` is disabled. The only declared repository is PaperMC Maven (`https://repo.papermc.io/repository/maven-public/`); remote build cache and publication credentials are property/environment-gated.
- **JUnit version split**: `paper-api` and `paper-server` use JUnit 6.0.3; `paper-checkstyle` uses JUnit 5.13.3. Do not assume one uniform test version.
- **CI**: `.github/workflows/build.yaml` runs on non-main pushes and selected PRs using `ubuntu-latest` and Zulu JDK 25. It runs `./gradlew applyPatches --stacktrace` then `./gradlew build --stacktrace`, uploads `TEST-*.xml` and Checkstyle reports, and builds/publishes a Paperclip jar when the `publish-pr` label selects it.

## Testing & QA

- **Frameworks and dependencies**: `paper-api` and `paper-server` use JUnit Jupiter 6.0.3, Mockito 5.22.0 (with a configured javaagent), and Hamcrest 2.2. `paper-server` adds JUnit Platform Suite 6.0.3, JUnit Pioneer 2.3.0, and ClassGraph 4.8.184. `paper-checkstyle` uses JUnit 5.13.3, Checkstyle 14.3.0, and JSpecify 1.0.0. The optional `paper-generator` uses JUnit 6.0.3.
- **API tests**: use Mockito stubs via `TestServer`/`AbstractTestingBase`, with `META-INF/services` test overrides for `RegistryAccess` and `ServerBuildInfo`; fixture and parameterized-test patterns live under `paper-api/src/test/java/org/bukkit/support/`.
- **Server tests**: annotate every test with one of `@Normal`, `@Legacy`, `@VanillaFeature`, `@AllFeatures`, or `@Slow`; `BaseExtension` rejects missing or multiple environment tags. `@Normal` mocks registries, while the other environments bootstrap real registries/datapacks through `RegistryHelper` and `DummyServerHelper`. Suites live under `paper-server/src/test/java/org/bukkit/support/suite/`.
- **Server test execution constraints**: only `**/**TestSuite.class` is included, tests run with `forkEvery = 1` and a temporary working directory, `Slow` is excluded by default, and the Mockito agent is supplied automatically. A bare test-class `--tests` filter does not match; select a suite class.
- **Checkstyle tests**: custom checks use `@CheckTest` and `CheckTestBuilder` with compiled fixtures under `paper-checkstyle/src/testData/java/`; fixture paths are relative to the module working directory, so do not override `workingDir`.
- **QA gates**: `./gradlew build` (or module `check`) runs tests, Checkstyle, and `scanJarForBadCalls` where registered. Checkstyle excludes `paper-server/src/minecraft/` and generated sources, and uses `paper-api/.checkstyle/ignored_directories.txt` and `paper-server/.checkstyle/ignored_directories.txt` for legacy/test paths; passing Checkstyle therefore does not cover every source tree. CI uploads `**/build/test-results/test/TEST-*.xml` and `*/build/reports/checkstyle/*.xml`.
- **Coverage/static analysis**: no JaCoCo coverage, coverage threshold, PIT mutation testing, SpotBugs, PMD, or Error Prone configuration is present. Add focused tests for behavior changes; do not report coverage numbers that the build does not measure.
- **Skipped or conditional tests**: `FactoryItemMaterialTest` is gated by system property `testEnv=full`; `PlayerProfileTest` methods require Mojang connectivity (`@EnableIfMojangServerAvailable`) and skip when offline; several tests are `@Disabled` (including `DeprecatedTest`, `EntityRemoveEventTest`, `MetaComparisonTest.testPlayerHead`, and `PerMaterialTest.isTransparent`). `test-plugin` has no automated tests and is for manual server smoke checks.
