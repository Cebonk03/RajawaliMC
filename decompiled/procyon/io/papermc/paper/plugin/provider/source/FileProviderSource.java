// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.source;

import java.nio.file.FileVisitResult;
import java.nio.file.attribute.BasicFileAttributes;
import org.jetbrains.annotations.Nullable;
import com.mojang.logging.LogUtils;
import org.bukkit.plugin.InvalidPluginException;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.nio.file.FileVisitor;
import java.util.Set;
import io.papermc.paper.plugin.configuration.PluginMeta;
import io.papermc.paper.SparksFly;
import io.papermc.paper.plugin.provider.type.PluginFileType;
import java.util.jar.JarFile;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.io.IOException;
import io.papermc.paper.plugin.PluginInitializerManager;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.function.Function;
import org.slf4j.Logger;
import java.nio.file.Path;

public class FileProviderSource implements ProviderSource<Path, Path>
{
    private static final Logger LOGGER;
    private final Function<Path, String> contextChecker;
    private final boolean applyRemap;
    
    public FileProviderSource(final Function<Path, String> contextChecker, final boolean applyRemap) {
        this.contextChecker = contextChecker;
        this.applyRemap = applyRemap;
    }
    
    public FileProviderSource(final Function<Path, String> contextChecker) {
        this(contextChecker, true);
    }
    
    @Override
    public Path prepareContext(Path context) throws IOException {
        final String source = this.contextChecker.apply(context);
        if (Files.notExists(context, new LinkOption[0])) {
            throw new IllegalArgumentException(source + " does not exist, cannot load a plugin from it!");
        }
        if (!Files.isRegularFile(context, new LinkOption[0])) {
            throw new IllegalArgumentException(source + " is not a file, cannot load a plugin from it!");
        }
        if (!context.getFileName().toString().endsWith(".jar")) {
            throw new IllegalArgumentException(source + " is not a jar file, cannot load a plugin from it!");
        }
        try {
            context = this.checkUpdate(context);
        }
        catch (final Exception exception) {
            throw new RuntimeException(source + " failed to update!", (Throwable)exception);
        }
        if (this.applyRemap && PluginInitializerManager.instance().pluginRemapper != null) {
            context = PluginInitializerManager.instance().pluginRemapper.rewritePlugin(context);
        }
        return context;
    }
    
    @Override
    public void registerProviders(final EntrypointHandler entrypointHandler, final Path context) throws Exception {
        final String source = this.contextChecker.apply(context);
        final JarFile file = new JarFile(context.toFile(), true, 1, JarFile.runtimeVersion());
        final PluginFileType<?, ?> type = PluginFileType.guessType(file);
        if (type == null) {
            if (file.getEntry("META-INF/versions.list") != null) {
                throw new RuntimeException(new IllegalArgumentException(String.valueOf(context) + " appears to be a server jar! Server jars do not belong in the plugin folder."));
            }
            throw new RuntimeException(new IllegalArgumentException(source + " does not contain a " + String.join(" or ", PluginFileType.getConfigTypes()) + "! Could not determine plugin type, cannot load a plugin from it!"));
        }
        else {
            final PluginMeta config = (PluginMeta)type.getConfig(file);
            if (config.getName().equals("spark") && config.getMainClass().equals("me.lucko.spark.bukkit.BukkitSparkPlugin") && !SparksFly.isPluginPreferred()) {
                FileProviderSource.LOGGER.info("The spark plugin will not be loaded as this server bundles the spark profiler.");
                return;
            }
            type.register(entrypointHandler, file, context);
        }
    }
    
    private Path checkUpdate(final Path file) throws InvalidPluginException {
        final PluginInitializerManager pluginSystem = PluginInitializerManager.instance();
        final Path updateDirectory = pluginSystem.pluginUpdatePath();
        if (updateDirectory == null || !Files.isDirectory(updateDirectory, new LinkOption[0])) {
            return file;
        }
        try {
            final String pluginName = this.getPluginName(file);
            final UpdateFileVisitor visitor = new UpdateFileVisitor(pluginName);
            Files.walkFileTree(updateDirectory, Set.of(), 1, visitor);
            if (visitor.getValidPlugin() != null) {
                final Path updateLocation = visitor.getValidPlugin();
                try {
                    Files.copy(updateLocation, file, StandardCopyOption.REPLACE_EXISTING);
                }
                catch (final IOException exception) {
                    throw new RuntimeException("Could not copy '" + String.valueOf(updateLocation) + "' to '" + String.valueOf(file) + "' in update plugin process", (Throwable)exception);
                }
                final Path renamedFile = file.resolveSibling(updateLocation.getFileName());
                try {
                    Files.move(file, renamedFile, StandardCopyOption.REPLACE_EXISTING);
                }
                catch (final IOException exception2) {
                    throw new RuntimeException("Could not rename '" + String.valueOf(file) + "' to '" + String.valueOf(renamedFile) + "' in update plugin process", (Throwable)exception2);
                }
                try {
                    Files.delete(updateLocation);
                }
                catch (final IOException exception2) {
                    throw new RuntimeException("Could not delete '" + String.valueOf(updateLocation) + "' from update folder in update plugin process", (Throwable)exception2);
                }
                return renamedFile;
            }
        }
        catch (final Exception e) {
            throw new InvalidPluginException(e);
        }
        return file;
    }
    
    private String getPluginName(final Path path) throws Exception {
        try (final JarFile file = new JarFile(path.toFile())) {
            final PluginFileType<?, ?> type = PluginFileType.guessType(file);
            if (type == null) {
                throw new IllegalArgumentException(String.valueOf(path) + " does not contain a " + String.join(" or ", PluginFileType.getConfigTypes()) + "! Could not determine plugin type, cannot load a plugin from it!");
            }
            return ((PluginMeta)type.getConfig(file)).getName();
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
    
    private class UpdateFileVisitor implements FileVisitor<Path>
    {
        private final String targetName;
        @Nullable
        private Path validPlugin;
        
        private UpdateFileVisitor(final String targetName) {
            this.targetName = targetName;
        }
        
        @Override
        public FileVisitResult preVisitDirectory(final Path dir, final BasicFileAttributes attrs) throws IOException {
            return FileVisitResult.CONTINUE;
        }
        
        @Override
        public FileVisitResult visitFile(final Path file, final BasicFileAttributes attrs) throws IOException {
            try {
                final String updatePluginName = FileProviderSource.this.getPluginName(file);
                if (this.targetName.equals(updatePluginName)) {
                    this.validPlugin = file;
                    return FileVisitResult.TERMINATE;
                }
            }
            catch (final Exception ex) {}
            return FileVisitResult.CONTINUE;
        }
        
        @Override
        public FileVisitResult visitFileFailed(final Path file, final IOException exc) throws IOException {
            return FileVisitResult.CONTINUE;
        }
        
        @Override
        public FileVisitResult postVisitDirectory(final Path dir, final IOException exc) throws IOException {
            return FileVisitResult.CONTINUE;
        }
        
        @Nullable
        public Path getValidPlugin() {
            return this.validPlugin;
        }
    }
}
