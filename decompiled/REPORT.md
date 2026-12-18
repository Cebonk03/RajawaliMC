# Decompilation Report

## Target

| Item | Value |
|---|---|
| Archive | `UniverseSpigot-1.21.11-hmm.jar` |
| Size | 42,504,375 bytes |
| SHA-256 | `81ce33f3dd5954ff40a19cf3ccea719263711437eddf02119faf368e5c5bce5e` |
| ZIP entries | 26,791 (19,182 `.class` files, 7,609 resources) |
| Minecraft version | `1.21.11` (`version.json`: protocol 774, pack 75.0 / 94.1, Java 21) |
| Brand / main class | `UniverseSpigot` / `com.universeprojects.bootstrap.BootstrapMain` |
| Runtime libraries | `bootstrap-libraries.txt`: 117 Maven artifacts downloaded by the bootstrap |

The jar is a partial/trimmed runtime jar: many referenced classes and outer classes are not present
inside it, and `BootstrapMain` downloads `bootstrap-libraries.txt` at runtime. This is why a plain
decompiler pass produces missing-class warnings and unresolved enum switches, and why external
libraries were supplied during decompilation.

## Environment

- GitHub Codespace `rajawali-decompile-j6wj6x7q5q2jg69` (`Cebonk03/RajawaliMC`), machine `standardLinux32gb` (4 cores, 16 GB RAM)
- OpenJDK `25.0.5.0.2` (class files are Java 21 / major 65)
- Vineflower `1.12.0`
- CFR `0.152`
- Procyon `0.6.0`
- 122 dependency jars: 113 of the 117 bootstrap libraries plus 9 extra annotation / Netty io_uring jars.
  Four bootstrap artifacts could not be downloaded from the configured Maven repositories:
  - `io/papermc/paper/paper-api/1.21.11-R0.1-SNAPSHOT/paper-api-1.21.11-R0.1-SNAPSHOT.jar`
  - `io/papermc/parchment/data/parchment/1.21.11-pre3+build.2/parchment-1.21.11-pre3+build.2.jar`
  - `com/velocitypowered/velocity-native/3.4.0-SNAPSHOT/velocity-native-3.4.0-SNAPSHOT.jar`
  - `me/lucko/spark-api/0.1-20240720.200737-2/spark-api-0.1-20240720.200737-2.jar`

## Outputs

| Decompiler | Java files | Size | Role |
|---|---:|---:|---|
| Vineflower 1.12.0 | 13,724 | ~94 MB | Primary output |
| CFR 0.152 | 13,666 | ~97 MB | Secondary reference |
| Procyon 0.6.0 | 10,955 | ~86 MB | Tertiary cross-check |

All three outputs decompile the same original jar. No original jar binary is stored here.

## Methods

### Vineflower (primary)

A context jar was built from the original jar by appending only missing `.class` entries from the
122 dependency jars (`merged-context.jar`). This lets Vineflower see missing enum constants,
compiler-generated switch maps, and nested classes while still decompiling the jar's own classes.

Options used:

```
java -Xmx11G -jar vineflower-1.12.0.jar \
  --folder --log-level=WARN --include-runtime=current --skip-extra-files=true \
  --thread-count=4 --decompile-generics=true --decompile-switch-expressions=true \
  --pattern-matching=true --decompile-preview=true --use-lvt-names=true \
  --use-method-parameters=true --only=<original class list> \
  merged-context.jar <output>
```

Post-processing applied to `decompiled/vineflower/`:

1. Removed 308 library-only classes introduced by the merged context jar.
2. Restored 25 orphan nested classes whose outer class is absent from the original jar as standalone
   files (previous Vineflower pass on the untouched jar; none had decompiler-failure markers).
3. Replaced two classes where Vineflower failed completely with CFR 0.152 output:
   - `ca/spottedleaf/moonrise/patches/chunk_system/scheduling/task/ChunkUpgradeGenericStatusTask.java`
   - `org/bukkit/inventory/ItemTypeRecipeChoiceImpl.java`
4. Fixed two protobuf classes whose switch referenced Vineflower's synthetic switch map:
   - `me/lucko/spark/paper/proto/SparkHeapProtos$HeapData.java`
   - `me/lucko/spark/paper/proto/SparkSamplerProtos$SamplerData.java`
   Replaced `1.$SwitchMap$...MethodToInvoke[method.ordinal()]` with `switch (method)` and mapped
   cases 1..7 using `SparkProtos$1.java` and verified against `javap -c` tableswitch targets.
5. Added three missing Spark proto classes from a single-class Vineflower pass:
   - `SparkProtos$WindowStatistics$Builder`
   - `SparkProtos$PlatformMetadata$Type$1`
   - `SparkSamplerProtos$SamplerMetadata$SamplerMode$1`
   and normalized their type references to the `$`-qualified names used by the other orphan files.
6. Removed 299 stale `Unable to simplify switch on enum` diagnostic comment blocks in 202 files;
   the emitted switches were already valid (0 synthetic `1.$SwitchMap` references remain after step 4).
7. Kept Vineflower's `// $VF: synthetic class` annotations (2,349 occurrences).

Final Vineflower checks:

- 13,724 `.java` files
- 0 `Couldn't be decompiled` markers
- 0 `1.$SwitchMap` synthetic references
- 0 top-level class entries from the jar missing
- Every referenced class name that is not declared in a file is either an inlined anonymous class
  or the string literal `"AbstractSkeleton$1"` in `MobGoalHelper` (not a type reference)

### CFR (secondary)

CFR was run against the original jar with all 122 dependency jars as `--extraclasspath`:

```
java -Xmx6G -jar cfr-0.152.jar UniverseSpigot-1.21.11-hmm.jar \
  --outputdir decompiled/cfr --extraclasspath <122 jars separated by ':'>
```

CFR output notes:

- 13,666 `.java` files
- 11 files contain a CFR method that failed to decompile (`ConfusedCFRException` / internal bug)
- 43 files still contain a `Could not load the following classes` header comment
- 58 classes emitted by Vineflower are absent from CFR output (mostly orphan nested classes whose
  outer class is missing from the jar, plus a few classes CFR skipped)

The 11 CFR method failures are in:
`com/destroystokyo/paper/PaperVersionFetcher.java`, `net/minecraft/util/HttpUtil.java`,
`net/minecraft/world/level/block/entity/SignText.java`,
`net/minecraft/server/commands/ExecuteCommand.java`, `io/sentry/SentryEnvelopeItem.java`,
`io/netty/util/NetUtil.java`, `io/netty/channel/epoll/AbstractEpollServerChannel.java`,
`org/jline/reader/impl/LineReaderImpl.java`, `org/jline/utils/NonBlockingReaderImpl.java`,
`org/jline/utils/NonBlockingInputStreamImpl.java`, and
`org/eclipse/aether/internal/impl/DefaultFileProcessor.java`.

### Procyon (tertiary)

Procyon was run on the original jar (it has no external-classpath option):

```
java -Xmx6G -jar procyon-decompiler-0.6.0.jar -o decompiled/procyon -eml \
  UniverseSpigot-1.21.11-hmm.jar
```

Procyon output notes:

- 10,955 `.java` files; nested classes are merged into their enclosing class files where possible
- Orphan nested classes without an outer class in the jar are skipped
- `package-info` and synthetic lambda files are not emitted
- Decompiler logged 8 top-level exception traces (4 `ClassCastException`, 3 `StackOverflowError`,
  1 `NullPointerException`) while continuing with exit code 0

## Accuracy Notes

- The primary source tree is `decompiled/vineflower/`; use CFR/Procyon for spot-checking or fallback.
- No `javac` build was attempted: the original jar is trimmed, some libraries are unavailable, and
  decompiler output is not guaranteed to be assignment/compile-ready.
- Verification focused on class coverage, declaration coverage, absence of decompiler-failure
  markers, and bytecode-level checks for the two manually corrected enum switches.
