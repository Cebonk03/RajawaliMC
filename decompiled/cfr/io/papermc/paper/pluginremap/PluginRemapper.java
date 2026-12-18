/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import io.papermc.paper.pluginremap.DebugLogger;
import io.papermc.paper.pluginremap.InsertManifestAttribute;
import io.papermc.paper.pluginremap.RemappedPluginIndex;
import io.papermc.paper.pluginremap.ReobfServer;
import io.papermc.paper.pluginremap.UnknownOriginRemappedPluginIndex;
import io.papermc.paper.util.AtomicFiles;
import io.papermc.paper.util.MappingEnvironment;
import io.papermc.paper.util.concurrent.ScalingThreadPool;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.jar.Manifest;
import java.util.stream.Stream;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import net.minecraft.util.ExceptionCollector;
import net.neoforged.art.api.Renamer;
import net.neoforged.art.api.SignatureStripperConfig;
import net.neoforged.art.api.Transformer;
import net.neoforged.srgutils.IMappingFile;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.slf4j.Logger;

@DefaultQualifier(value=NonNull.class)
public final class PluginRemapper {
    public static final boolean DEBUG_LOGGING = Boolean.getBoolean("Paper.PluginRemapperDebug");
    private static final String PAPER_REMAPPED = ".paper-remapped";
    private static final String UNKNOWN_ORIGIN = "unknown-origin";
    private static final String LIBRARIES = "libraries";
    private static final String EXTRA_PLUGINS = "extra-plugins";
    private static final String REMAP_CLASSPATH = "remap-classpath";
    private static final String REVERSED_MAPPINGS = "mappings/reversed";
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private final ExecutorService threadPool = PluginRemapper.createThreadPool();
    private final ReobfServer reobf;
    private final RemappedPluginIndex remappedPlugins;
    private final RemappedPluginIndex extraPlugins;
    private final UnknownOriginRemappedPluginIndex unknownOrigin;
    private final UnknownOriginRemappedPluginIndex libraries;
    private @Nullable CompletableFuture<IMappingFile> reversedMappings;
    private static transient /* synthetic */ String jkGFqVYVjh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PluginRemapper(Path pluginsDir) {
        CompletableFuture<IMappingFile> mappings = CompletableFuture.supplyAsync(PluginRemapper::loadReobfMappings, this.threadPool);
        Path remappedPlugins = pluginsDir.resolve(PAPER_REMAPPED);
        this.reversedMappings = this.reversedMappingsFuture(() -> mappings, remappedPlugins, this.threadPool);
        this.reobf = new ReobfServer(remappedPlugins.resolve(REMAP_CLASSPATH), mappings, this.threadPool);
        this.remappedPlugins = new RemappedPluginIndex(remappedPlugins, false);
        this.extraPlugins = new RemappedPluginIndex(this.remappedPlugins.dir().resolve(EXTRA_PLUGINS), true);
        this.unknownOrigin = new UnknownOriginRemappedPluginIndex(this.remappedPlugins.dir().resolve(UNKNOWN_ORIGIN));
        this.libraries = new UnknownOriginRemappedPluginIndex(this.remappedPlugins.dir().resolve(LIBRARIES));
    }

    public static @Nullable PluginRemapper create(Path pluginsDir) {
        if (MappingEnvironment.reobf() || !MappingEnvironment.hasMappings()) {
            return null;
        }
        try {
            return new PluginRemapper(pluginsDir);
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to create PluginRemapper, try deleting the '" + String.valueOf(pluginsDir.resolve(PAPER_REMAPPED)) + "' directory", e);
        }
    }

    public void shutdown() {
        boolean didShutdown;
        this.threadPool.shutdown();
        this.save(true);
        try {
            didShutdown = this.threadPool.awaitTermination(3L, TimeUnit.SECONDS);
        }
        catch (InterruptedException ex) {
            didShutdown = false;
        }
        if (!didShutdown) {
            this.threadPool.shutdownNow();
        }
    }

    public void save(boolean clean) {
        this.remappedPlugins.write();
        this.extraPlugins.write();
        this.unknownOrigin.write(clean);
        this.libraries.write(clean);
    }

    public void loadingPlugins() {
        if (this.reversedMappings == null) {
            this.reversedMappings = this.reversedMappingsFuture(() -> CompletableFuture.supplyAsync(PluginRemapper::loadReobfMappings, this.threadPool), this.remappedPlugins.dir(), this.threadPool);
        }
    }

    public void pluginsEnabled() {
        this.reversedMappings = null;
        this.save(false);
    }

    public List<Path> remapLibraries(List<Path> libraries) {
        ArrayList<CompletableFuture<Path>> tasks = new ArrayList<CompletableFuture<Path>>();
        for (Path lib : libraries) {
            if (!lib.getFileName().toString().endsWith(".jar")) {
                if (DEBUG_LOGGING) {
                    LOGGER.info("Library '{}' is not a jar.", (Object)lib);
                }
                tasks.add(CompletableFuture.completedFuture(lib));
                continue;
            }
            @Nullable Path cached = this.libraries.getIfPresent(lib);
            if (cached != null) {
                if (DEBUG_LOGGING) {
                    LOGGER.info("Library '{}' has not changed since last remap.", (Object)lib);
                }
                tasks.add(CompletableFuture.completedFuture(cached));
                continue;
            }
            tasks.add(this.remapLibrary(this.libraries, lib));
        }
        return PluginRemapper.waitForAll(tasks);
    }

    public Path rewritePlugin(Path plugin) {
        if (plugin.getParent().equals(this.remappedPlugins.dir()) || plugin.getParent().equals(this.extraPlugins.dir())) {
            return plugin;
        }
        @Nullable Path cached = this.unknownOrigin.getIfPresent(plugin);
        if (cached != null) {
            if (DEBUG_LOGGING) {
                LOGGER.info("Plugin '{}' has not changed since last remap.", (Object)plugin);
            }
            return cached;
        }
        return this.remapPlugin(this.unknownOrigin, plugin).join();
    }

    public List<Path> rewriteExtraPlugins(List<Path> plugins) {
        @Nullable List<Path> allCached = this.extraPlugins.getAllIfPresent(plugins);
        if (allCached != null) {
            if (DEBUG_LOGGING) {
                LOGGER.info("All extra plugins have a remapped variant cached.");
            }
            return allCached;
        }
        ArrayList<CompletableFuture<Path>> tasks = new ArrayList<CompletableFuture<Path>>();
        for (Path file : plugins) {
            @Nullable Path cached = this.extraPlugins.getIfPresent(file);
            if (cached != null) {
                if (DEBUG_LOGGING) {
                    LOGGER.info("Extra plugin '{}' has not changed since last remap.", (Object)file);
                }
                tasks.add(CompletableFuture.completedFuture(cached));
                continue;
            }
            tasks.add(this.remapPlugin(this.extraPlugins, file));
        }
        return PluginRemapper.waitForAll(tasks);
    }

    public List<Path> rewritePluginDirectory(List<Path> jars) {
        @Nullable List<Path> remappedJars = this.remappedPlugins.getAllIfPresent(jars);
        if (remappedJars != null) {
            if (DEBUG_LOGGING) {
                LOGGER.info("All plugins have a remapped variant cached.");
            }
            return remappedJars;
        }
        ArrayList<CompletableFuture<Path>> tasks = new ArrayList<CompletableFuture<Path>>();
        for (Path file : jars) {
            @Nullable Path existingFile = this.remappedPlugins.getIfPresent(file);
            if (existingFile != null) {
                if (DEBUG_LOGGING) {
                    LOGGER.info("Plugin '{}' has not changed since last remap.", (Object)file);
                }
                tasks.add(CompletableFuture.completedFuture(existingFile));
                continue;
            }
            tasks.add(this.remapPlugin(this.remappedPlugins, file));
        }
        return PluginRemapper.waitForAll(tasks);
    }

    private static IMappingFile reverse(IMappingFile mappings) {
        if (DEBUG_LOGGING) {
            LOGGER.info("Reversing mappings...");
        }
        long start = System.currentTimeMillis();
        IMappingFile reversed = mappings.reverse();
        if (DEBUG_LOGGING) {
            LOGGER.info("Done reversing mappings in {}ms.", (Object)(System.currentTimeMillis() - start));
        }
        return reversed;
    }

    private CompletableFuture<IMappingFile> reversedMappingsFuture(Supplier<CompletableFuture<IMappingFile>> mappingsFuture, Path remappedPlugins, Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String mappingsHash = MappingEnvironment.mappingsHash();
                String fName = mappingsHash + ".tiny";
                Path reversedMappings1 = remappedPlugins.resolve(REVERSED_MAPPINGS);
                Path file = reversedMappings1.resolve(fName);
                if (Files.isDirectory(reversedMappings1, new LinkOption[0])) {
                    if (Files.isRegularFile(file, new LinkOption[0])) {
                        return CompletableFuture.completedFuture(PluginRemapper.loadMappings("Reversed", Files.newInputStream(file, new OpenOption[0])));
                    }
                    for (Path oldFile : PluginRemapper.list(reversedMappings1, x$0 -> Files.isRegularFile(x$0, new LinkOption[0]))) {
                        Files.delete(oldFile);
                    }
                } else {
                    Files.createDirectories(reversedMappings1, new FileAttribute[0]);
                }
                return ((CompletableFuture)mappingsFuture.get()).thenApply(loadedMappings -> {
                    IMappingFile reversed = PluginRemapper.reverse(loadedMappings);
                    try {
                        AtomicFiles.atomicWrite(file, writeTo -> reversed.write((Path)writeTo, IMappingFile.Format.TINY, false));
                    }
                    catch (IOException e) {
                        throw new RuntimeException("Failed to write reversed mappings", e);
                    }
                    return reversed;
                });
            }
            catch (IOException e) {
                throw new RuntimeException("Failed to load reversed mappings", e);
            }
        }, executor).thenCompose(f -> f);
    }

    private CompletableFuture<Path> remapPlugin(RemappedPluginIndex index, Path inputFile) {
        return this.remap(index, inputFile, false);
    }

    private CompletableFuture<Path> remapLibrary(RemappedPluginIndex index, Path inputFile) {
        return this.remap(index, inputFile, true);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private CompletableFuture<Path> remap(RemappedPluginIndex index, Path inputFile, boolean library) {
        Path destination = index.input(inputFile);
        try (FileSystem fs = FileSystems.newFileSystem(inputFile, new HashMap());){
            CompletableFuture<Path> completableFuture;
            boolean mojangMappedManifest;
            String ns;
            Path manifestPath = fs.getPath("META-INF/MANIFEST.MF", new String[0]);
            if (Files.exists(manifestPath, new LinkOption[0])) {
                Manifest manifest;
                try (BufferedInputStream in = new BufferedInputStream(Files.newInputStream(manifestPath, new OpenOption[0]));){
                    manifest = new Manifest(in);
                }
                ns = manifest.getMainAttributes().getValue("paperweight-mappings-namespace");
            } else {
                ns = null;
            }
            if (ns != null && !InsertManifestAttribute.KNOWN_NAMESPACES.contains(ns)) {
                throw new RuntimeException("Failed to remap plugin " + String.valueOf(inputFile) + " with unknown mapping namespace '" + ns + "'");
            }
            boolean bl = mojangMappedManifest = ns != null && (ns.equals("mojang") || ns.equals("mojang+yarn"));
            if (library) {
                if (mojangMappedManifest) {
                    if (DEBUG_LOGGING) {
                        LOGGER.info("Library '{}' is already Mojang mapped.", (Object)inputFile);
                    }
                    index.skip(inputFile);
                    completableFuture = CompletableFuture.completedFuture(inputFile);
                    return completableFuture;
                }
                if (ns != null) return this.reobf.remapped().thenApplyAsync(reobfServer -> {
                    LOGGER.info("Remapping {} '{}'...", (Object)(library ? "library" : "plugin"), (Object)inputFile);
                    long start = System.currentTimeMillis();
                    try (DebugLogger logger = DebugLogger.forOutputFile(destination);
                         Renamer renamer = Renamer.builder().add(Transformer.renamerFactory(this.mappings(), false)).add(InsertManifestAttribute.addNamespaceManifestAttribute("mojang+yarn")).add(Transformer.signatureStripperFactory(SignatureStripperConfig.ALL)).lib(reobfServer.toFile()).threads(1).logger(logger).debug(logger.debug()).build();){
                        renamer.run(inputFile.toFile(), destination.toFile());
                    }
                    catch (Exception ex) {
                        throw new RuntimeException("Failed to remap plugin jar '" + String.valueOf(inputFile) + "'", ex);
                    }
                    LOGGER.info("Done remapping {} '{}' in {}ms.", library ? "library" : "plugin", inputFile, System.currentTimeMillis() - start);
                    return destination;
                }, (Executor)this.threadPool);
                if (DEBUG_LOGGING) {
                    LOGGER.info("Library '{}' does not specify a mappings namespace (not remapping).", (Object)inputFile);
                }
                index.skip(inputFile);
                completableFuture = CompletableFuture.completedFuture(inputFile);
                return completableFuture;
            }
            if (mojangMappedManifest) {
                if (DEBUG_LOGGING) {
                    LOGGER.info("Plugin '{}' is already Mojang mapped.", (Object)inputFile);
                }
                index.skip(inputFile);
                completableFuture = CompletableFuture.completedFuture(inputFile);
                return completableFuture;
            }
            if (ns != null) return this.reobf.remapped().thenApplyAsync(reobfServer -> {
                LOGGER.info("Remapping {} '{}'...", (Object)(library ? "library" : "plugin"), (Object)inputFile);
                long start = System.currentTimeMillis();
                try (DebugLogger logger = DebugLogger.forOutputFile(destination);
                     Renamer renamer = Renamer.builder().add(Transformer.renamerFactory(this.mappings(), false)).add(InsertManifestAttribute.addNamespaceManifestAttribute("mojang+yarn")).add(Transformer.signatureStripperFactory(SignatureStripperConfig.ALL)).lib(reobfServer.toFile()).threads(1).logger(logger).debug(logger.debug()).build();){
                    renamer.run(inputFile.toFile(), destination.toFile());
                }
                catch (Exception ex) {
                    throw new RuntimeException("Failed to remap plugin jar '" + String.valueOf(inputFile) + "'", ex);
                }
                LOGGER.info("Done remapping {} '{}' in {}ms.", library ? "library" : "plugin", inputFile, System.currentTimeMillis() - start);
                return destination;
            }, (Executor)this.threadPool);
            if (!Files.exists(fs.getPath("paper-plugin.yml", new String[0]), new LinkOption[0])) return this.reobf.remapped().thenApplyAsync(reobfServer -> {
                LOGGER.info("Remapping {} '{}'...", (Object)(library ? "library" : "plugin"), (Object)inputFile);
                long start = System.currentTimeMillis();
                try (DebugLogger logger = DebugLogger.forOutputFile(destination);
                     Renamer renamer = Renamer.builder().add(Transformer.renamerFactory(this.mappings(), false)).add(InsertManifestAttribute.addNamespaceManifestAttribute("mojang+yarn")).add(Transformer.signatureStripperFactory(SignatureStripperConfig.ALL)).lib(reobfServer.toFile()).threads(1).logger(logger).debug(logger.debug()).build();){
                    renamer.run(inputFile.toFile(), destination.toFile());
                }
                catch (Exception ex) {
                    throw new RuntimeException("Failed to remap plugin jar '" + String.valueOf(inputFile) + "'", ex);
                }
                LOGGER.info("Done remapping {} '{}' in {}ms.", library ? "library" : "plugin", inputFile, System.currentTimeMillis() - start);
                return destination;
            }, (Executor)this.threadPool);
            if (DEBUG_LOGGING) {
                LOGGER.info("Plugin '{}' is a Paper plugin with no namespace specified.", (Object)inputFile);
            }
            index.skip(inputFile);
            completableFuture = CompletableFuture.completedFuture(inputFile);
            return completableFuture;
        }
        catch (IOException ex) {
            return CompletableFuture.failedFuture(new RuntimeException("Failed to open plugin jar " + String.valueOf(inputFile), ex));
        }
    }

    private IMappingFile mappings() {
        @Nullable CompletableFuture<IMappingFile> mappings = this.reversedMappings;
        if (mappings == null) {
            return this.reversedMappingsFuture(() -> CompletableFuture.supplyAsync(PluginRemapper::loadReobfMappings, Runnable::run), this.remappedPlugins.dir(), Runnable::run).join();
        }
        return mappings.join();
    }

    private static IMappingFile loadReobfMappings() {
        return PluginRemapper.loadMappings("Reobf", MappingEnvironment.mappingsStream());
    }

    private static IMappingFile loadMappings(String name, InputStream stream) {
        IMappingFile iMappingFile;
        block10: {
            InputStream inputStream = stream;
            try {
                if (DEBUG_LOGGING) {
                    LOGGER.info("Loading {} mappings...", (Object)name);
                }
                long start = System.currentTimeMillis();
                IMappingFile load = IMappingFile.load(stream);
                if (DEBUG_LOGGING) {
                    LOGGER.info("Done loading {} mappings in {}ms.", (Object)name, (Object)(System.currentTimeMillis() - start));
                }
                iMappingFile = load;
                if (inputStream == null) break block10;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException ex) {
                    throw new RuntimeException("Failed to load " + name + " mappings", ex);
                }
            }
            inputStream.close();
        }
        return iMappingFile;
    }

    static List<Path> list(Path dir, Predicate<Path> filter) {
        List<Path> list;
        block8: {
            Stream<Path> stream = Files.list(dir);
            try {
                list = stream.filter(filter).toList();
                if (stream == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (stream != null) {
                        try {
                            stream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException ex) {
                    throw new RuntimeException("Failed to list directory '" + String.valueOf(dir) + "'", ex);
                }
            }
            stream.close();
        }
        return list;
    }

    private static List<Path> waitForAll(List<CompletableFuture<Path>> tasks) {
        ExceptionCollector<CompletionException> collector = new ExceptionCollector<CompletionException>();
        ArrayList<Path> ret = new ArrayList<Path>();
        for (CompletableFuture<Path> task : tasks) {
            try {
                ret.add(task.join());
            }
            catch (CompletionException ex) {
                collector.add(ex);
            }
        }
        try {
            collector.throwIfPresent();
        }
        catch (Exception ex) {
            LOGGER.error("Encountered exception remapping plugins", ex);
        }
        return ret;
    }

    private static ThreadPoolExecutor createThreadPool() {
        return new ThreadPoolExecutor(0, 4, 5L, TimeUnit.SECONDS, ScalingThreadPool.createUnboundedQueue(), new ThreadFactoryBuilder().setNameFormat("Paper Plugin Remapper Thread - %1$d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(LOGGER)).build(), ScalingThreadPool.defaultReEnqueuePolicy());
    }
}

