// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletionStage;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.papermc.paper.util.concurrent.ScalingThreadPool;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.CompletionException;
import net.minecraft.util.ExceptionCollector;
import java.util.stream.Stream;
import java.util.function.Predicate;
import java.io.InputStream;
import java.nio.file.FileSystem;
import java.util.function.Consumer;
import net.neoforged.art.api.SignatureStripperConfig;
import net.neoforged.art.api.Transformer;
import net.neoforged.art.api.Renamer;
import java.util.jar.Manifest;
import java.io.BufferedInputStream;
import java.util.Map;
import java.nio.file.FileSystems;
import java.util.HashMap;
import java.io.IOException;
import org.spongepowered.configurate.util.CheckedConsumer;
import io.papermc.paper.util.AtomicFiles;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.OpenOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.function.Supplier;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import io.papermc.paper.util.MappingEnvironment;
import java.util.concurrent.Executor;
import java.nio.file.Path;
import net.neoforged.srgutils.IMappingFile;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import org.slf4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class PluginRemapper
{
    public static final boolean DEBUG_LOGGING;
    private static final String PAPER_REMAPPED = ".paper-remapped";
    private static final String UNKNOWN_ORIGIN = "unknown-origin";
    private static final String LIBRARIES = "libraries";
    private static final String EXTRA_PLUGINS = "extra-plugins";
    private static final String REMAP_CLASSPATH = "remap-classpath";
    private static final String REVERSED_MAPPINGS = "mappings/reversed";
    private static final Logger LOGGER;
    private final ExecutorService threadPool;
    private final ReobfServer reobf;
    private final RemappedPluginIndex remappedPlugins;
    private final RemappedPluginIndex extraPlugins;
    private final UnknownOriginRemappedPluginIndex unknownOrigin;
    private final UnknownOriginRemappedPluginIndex libraries;
    private CompletableFuture<IMappingFile> reversedMappings;
    
    public PluginRemapper(final Path pluginsDir) {
        this.threadPool = createThreadPool();
        final CompletableFuture<IMappingFile> mappings = CompletableFuture.supplyAsync(PluginRemapper::loadReobfMappings, this.threadPool);
        final Path remappedPlugins = pluginsDir.resolve(".paper-remapped");
        this.reversedMappings = this.reversedMappingsFuture(() -> mappings, remappedPlugins, (Executor)this.threadPool);
        this.reobf = new ReobfServer(remappedPlugins.resolve("remap-classpath"), mappings, this.threadPool);
        this.remappedPlugins = new RemappedPluginIndex(remappedPlugins, false);
        this.extraPlugins = new RemappedPluginIndex(this.remappedPlugins.dir().resolve("extra-plugins"), true);
        this.unknownOrigin = new UnknownOriginRemappedPluginIndex(this.remappedPlugins.dir().resolve("unknown-origin"));
        this.libraries = new UnknownOriginRemappedPluginIndex(this.remappedPlugins.dir().resolve("libraries"));
    }
    
    public static PluginRemapper create(final Path pluginsDir) {
        if (MappingEnvironment.reobf() || !MappingEnvironment.hasMappings()) {
            return null;
        }
        try {
            return new PluginRemapper(pluginsDir);
        }
        catch (final Exception e) {
            throw new RuntimeException("Failed to create PluginRemapper, try deleting the '" + String.valueOf(pluginsDir.resolve(".paper-remapped")) + "' directory", (Throwable)e);
        }
    }
    
    public void shutdown() {
        this.threadPool.shutdown();
        this.save(true);
        boolean didShutdown;
        try {
            didShutdown = this.threadPool.awaitTermination(3L, TimeUnit.SECONDS);
        }
        catch (final InterruptedException ex) {
            didShutdown = false;
        }
        if (!didShutdown) {
            this.threadPool.shutdownNow();
        }
    }
    
    public void save(final boolean clean) {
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
    
    public List<Path> remapLibraries(final List<Path> libraries) {
        final List<CompletableFuture<Path>> tasks = new ArrayList<CompletableFuture<Path>>();
        for (final Path lib : libraries) {
            if (!lib.getFileName().toString().endsWith(".jar")) {
                if (PluginRemapper.DEBUG_LOGGING) {
                    PluginRemapper.LOGGER.info("Library '{}' is not a jar.", lib);
                }
                tasks.add(CompletableFuture.completedFuture(lib));
            }
            else {
                final Path cached = this.libraries.getIfPresent(lib);
                if (cached != null) {
                    if (PluginRemapper.DEBUG_LOGGING) {
                        PluginRemapper.LOGGER.info("Library '{}' has not changed since last remap.", lib);
                    }
                    tasks.add(CompletableFuture.completedFuture(cached));
                }
                else {
                    tasks.add(this.remapLibrary(this.libraries, lib));
                }
            }
        }
        return waitForAll(tasks);
    }
    
    public Path rewritePlugin(final Path plugin) {
        if (plugin.getParent().equals(this.remappedPlugins.dir()) || plugin.getParent().equals(this.extraPlugins.dir())) {
            return plugin;
        }
        final Path cached = this.unknownOrigin.getIfPresent(plugin);
        if (cached != null) {
            if (PluginRemapper.DEBUG_LOGGING) {
                PluginRemapper.LOGGER.info("Plugin '{}' has not changed since last remap.", plugin);
            }
            return cached;
        }
        return this.remapPlugin(this.unknownOrigin, plugin).join();
    }
    
    public List<Path> rewriteExtraPlugins(final List<Path> plugins) {
        final List<Path> allCached = this.extraPlugins.getAllIfPresent(plugins);
        if (allCached != null) {
            if (PluginRemapper.DEBUG_LOGGING) {
                PluginRemapper.LOGGER.info("All extra plugins have a remapped variant cached.");
            }
            return allCached;
        }
        final List<CompletableFuture<Path>> tasks = new ArrayList<CompletableFuture<Path>>();
        for (final Path file : plugins) {
            final Path cached = this.extraPlugins.getIfPresent(file);
            if (cached != null) {
                if (PluginRemapper.DEBUG_LOGGING) {
                    PluginRemapper.LOGGER.info("Extra plugin '{}' has not changed since last remap.", file);
                }
                tasks.add(CompletableFuture.completedFuture(cached));
            }
            else {
                tasks.add(this.remapPlugin(this.extraPlugins, file));
            }
        }
        return waitForAll(tasks);
    }
    
    public List<Path> rewritePluginDirectory(final List<Path> jars) {
        final List<Path> remappedJars = this.remappedPlugins.getAllIfPresent(jars);
        if (remappedJars != null) {
            if (PluginRemapper.DEBUG_LOGGING) {
                PluginRemapper.LOGGER.info("All plugins have a remapped variant cached.");
            }
            return remappedJars;
        }
        final List<CompletableFuture<Path>> tasks = new ArrayList<CompletableFuture<Path>>();
        for (final Path file : jars) {
            final Path existingFile = this.remappedPlugins.getIfPresent(file);
            if (existingFile != null) {
                if (PluginRemapper.DEBUG_LOGGING) {
                    PluginRemapper.LOGGER.info("Plugin '{}' has not changed since last remap.", file);
                }
                tasks.add(CompletableFuture.completedFuture(existingFile));
            }
            else {
                tasks.add(this.remapPlugin(this.remappedPlugins, file));
            }
        }
        return waitForAll(tasks);
    }
    
    private static IMappingFile reverse(final IMappingFile mappings) {
        if (PluginRemapper.DEBUG_LOGGING) {
            PluginRemapper.LOGGER.info("Reversing mappings...");
        }
        final long start = System.currentTimeMillis();
        final IMappingFile reversed = mappings.reverse();
        if (PluginRemapper.DEBUG_LOGGING) {
            PluginRemapper.LOGGER.info("Done reversing mappings in {}ms.", (Object)(System.currentTimeMillis() - start));
        }
        return reversed;
    }
    
    private CompletableFuture<IMappingFile> reversedMappingsFuture(final Supplier<CompletableFuture<IMappingFile>> mappingsFuture, final Path remappedPlugins, final Executor executor) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                final String mappingsHash = MappingEnvironment.mappingsHash();
                final String fName = mappingsHash + ".tiny";
                final Path reversedMappings1 = remappedPlugins.resolve("mappings/reversed");
                final Path file = reversedMappings1.resolve(fName);
                if (Files.isDirectory(reversedMappings1, new LinkOption[0])) {
                    if (Files.isRegularFile(file, new LinkOption[0])) {
                        return CompletableFuture.completedFuture(loadMappings("Reversed", Files.newInputStream(file, new OpenOption[0])));
                    }
                    else {
                        list(reversedMappings1, x$0 -> Files.isRegularFile(x$0, new LinkOption[0])).iterator();
                        final Iterator iterator;
                        while (iterator.hasNext()) {
                            final Path oldFile = iterator.next();
                            Files.delete(oldFile);
                        }
                    }
                }
                else {
                    Files.createDirectories(reversedMappings1, (FileAttribute<?>[])new FileAttribute[0]);
                }
                return mappingsFuture.get().thenApply(loadedMappings -> {
                    final IMappingFile reversed = reverse(loadedMappings);
                    try {
                        AtomicFiles.atomicWrite(file, (CheckedConsumer<Path, IOException>)(writeTo -> reversed.write(writeTo, IMappingFile.Format.TINY, false)));
                    }
                    catch (final IOException e2) {
                        throw new RuntimeException("Failed to write reversed mappings", e2);
                    }
                    return reversed;
                });
            }
            catch (final IOException e) {
                throw new RuntimeException("Failed to load reversed mappings", e);
            }
        }, executor).thenCompose(f -> f);
    }
    
    private CompletableFuture<Path> remapPlugin(final RemappedPluginIndex index, final Path inputFile) {
        return this.remap(index, inputFile, false);
    }
    
    private CompletableFuture<Path> remapLibrary(final RemappedPluginIndex index, final Path inputFile) {
        return this.remap(index, inputFile, true);
    }
    
    private CompletableFuture<Path> remap(final RemappedPluginIndex index, final Path inputFile, final boolean library) {
        final Path destination = index.input(inputFile);
        try (final FileSystem fs = FileSystems.newFileSystem(inputFile, new HashMap<String, Object>())) {
            final Path manifestPath = fs.getPath("META-INF/MANIFEST.MF", new String[0]);
            String ns;
            if (Files.exists(manifestPath, new LinkOption[0])) {
                Manifest manifest;
                try (final InputStream in = new BufferedInputStream(Files.newInputStream(manifestPath, new OpenOption[0]))) {
                    manifest = new Manifest(in);
                }
                ns = manifest.getMainAttributes().getValue("paperweight-mappings-namespace");
            }
            else {
                ns = null;
            }
            if (ns != null && !InsertManifestAttribute.KNOWN_NAMESPACES.contains(ns)) {
                throw new RuntimeException("Failed to remap plugin " + String.valueOf(inputFile) + " with unknown mapping namespace '" + ns);
            }
            final boolean mojangMappedManifest = ns != null && (ns.equals("mojang") || ns.equals("mojang+yarn"));
            if (library) {
                if (mojangMappedManifest) {
                    if (PluginRemapper.DEBUG_LOGGING) {
                        PluginRemapper.LOGGER.info("Library '{}' is already Mojang mapped.", inputFile);
                    }
                    index.skip(inputFile);
                    final CompletableFuture<Path> completedFuture = CompletableFuture.completedFuture(inputFile);
                    if (fs != null) {
                        fs.close();
                    }
                    return completedFuture;
                }
                if (ns == null) {
                    if (PluginRemapper.DEBUG_LOGGING) {
                        PluginRemapper.LOGGER.info("Library '{}' does not specify a mappings namespace (not remapping).", inputFile);
                    }
                    index.skip(inputFile);
                    final CompletableFuture<Path> completedFuture2 = CompletableFuture.completedFuture(inputFile);
                    if (fs != null) {
                        fs.close();
                    }
                    return completedFuture2;
                }
            }
            else {
                if (mojangMappedManifest) {
                    if (PluginRemapper.DEBUG_LOGGING) {
                        PluginRemapper.LOGGER.info("Plugin '{}' is already Mojang mapped.", inputFile);
                    }
                    index.skip(inputFile);
                    final CompletableFuture<Path> completedFuture3 = CompletableFuture.completedFuture(inputFile);
                    if (fs != null) {
                        fs.close();
                    }
                    return completedFuture3;
                }
                if (ns == null && Files.exists(fs.getPath("paper-plugin.yml", new String[0]), new LinkOption[0])) {
                    if (PluginRemapper.DEBUG_LOGGING) {
                        PluginRemapper.LOGGER.info("Plugin '{}' is a Paper plugin with no namespace specified.", inputFile);
                    }
                    index.skip(inputFile);
                    final CompletableFuture<Path> completedFuture4 = CompletableFuture.completedFuture(inputFile);
                    if (fs != null) {
                        fs.close();
                    }
                    return completedFuture4;
                }
            }
        }
        catch (final IOException ex) {
            return CompletableFuture.failedFuture(new RuntimeException("Failed to open plugin jar " + String.valueOf(inputFile), (Throwable)ex));
        }
        return this.reobf.remapped().thenApplyAsync(reobfServer -> {
            PluginRemapper.LOGGER.info("Remapping {} '{}'...", library ? "library" : "plugin", inputFile);
            final long start = System.currentTimeMillis();
            try (final DebugLogger logger = DebugLogger.forOutputFile(destination);
                 final Renamer renamer = Renamer.builder().add(Transformer.renamerFactory(this.mappings(), false)).add(InsertManifestAttribute.addNamespaceManifestAttribute("mojang+yarn")).add(Transformer.signatureStripperFactory(SignatureStripperConfig.ALL)).lib(reobfServer.toFile()).threads(1).logger(logger).debug(logger.debug()).build()) {
                renamer.run(inputFile.toFile(), destination.toFile());
            }
            catch (final Exception ex2) {
                throw new RuntimeException("Failed to remap plugin jar '" + String.valueOf(inputFile), (Throwable)ex2);
            }
            PluginRemapper.LOGGER.info("Done remapping {} '{}' in {}ms.", library ? "library" : "plugin", inputFile, System.currentTimeMillis() - start);
            return destination;
        }, (Executor)this.threadPool);
    }
    
    private IMappingFile mappings() {
        final CompletableFuture<IMappingFile> mappings = this.reversedMappings;
        if (mappings == null) {
            return this.reversedMappingsFuture(() -> CompletableFuture.supplyAsync(PluginRemapper::loadReobfMappings, Runnable::run), this.remappedPlugins.dir(), Runnable::run).join();
        }
        return mappings.join();
    }
    
    private static IMappingFile loadReobfMappings() {
        return loadMappings("Reobf", MappingEnvironment.mappingsStream());
    }
    
    private static IMappingFile loadMappings(final String name, final InputStream stream) {
        try (stream) {
            if (PluginRemapper.DEBUG_LOGGING) {
                PluginRemapper.LOGGER.info("Loading {} mappings...", name);
            }
            final long start = System.currentTimeMillis();
            final IMappingFile load = IMappingFile.load(stream);
            if (PluginRemapper.DEBUG_LOGGING) {
                PluginRemapper.LOGGER.info("Done loading {} mappings in {}ms.", name, System.currentTimeMillis() - start);
            }
            return load;
        }
        catch (final IOException ex) {
            throw new RuntimeException("Failed to load " + name + " mappings", (Throwable)ex);
        }
    }
    
    static List<Path> list(final Path dir, final Predicate<Path> filter) {
        try (final Stream<Path> stream = Files.list(dir)) {
            return stream.filter(filter).toList();
        }
        catch (final IOException ex) {
            throw new RuntimeException("Failed to list directory '" + String.valueOf(dir), (Throwable)ex);
        }
    }
    
    private static List<Path> waitForAll(final List<CompletableFuture<Path>> tasks) {
        final ExceptionCollector<Exception> collector = new ExceptionCollector<Exception>();
        final List<Path> ret = new ArrayList<Path>();
        for (final CompletableFuture<Path> task : tasks) {
            try {
                ret.add(task.join());
            }
            catch (final CompletionException ex) {
                collector.add(ex);
            }
        }
        try {
            collector.throwIfPresent();
        }
        catch (final Exception ex2) {
            PluginRemapper.LOGGER.error("Encountered exception remapping plugins", ex2);
        }
        return ret;
    }
    
    private static ThreadPoolExecutor createThreadPool() {
        return new ThreadPoolExecutor(0, 4, 5L, TimeUnit.SECONDS, ScalingThreadPool.createUnboundedQueue(), new ThreadFactoryBuilder().setNameFormat("Paper Plugin Remapper Thread - %1$d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(PluginRemapper.LOGGER)).build(), ScalingThreadPool.defaultReEnqueuePolicy());
    }
    
    static {
        DEBUG_LOGGING = Boolean.getBoolean("Paper.PluginRemapperDebug");
        LOGGER = LogUtils.getClassLogger();
    }
}
