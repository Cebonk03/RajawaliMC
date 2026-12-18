// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.source;

import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import java.nio.file.FileVisitOption;
import java.util.function.Consumer;
import java.util.Iterator;
import io.papermc.paper.plugin.entrypoint.EntrypointHandler;
import java.io.IOException;
import io.papermc.paper.plugin.PluginInitializerManager;
import java.util.ArrayList;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import org.slf4j.Logger;
import java.util.List;
import java.nio.file.Path;

public class DirectoryProviderSource implements ProviderSource<Path, List<Path>>
{
    public static final DirectoryProviderSource INSTANCE;
    public static final DirectoryProviderSource INSTANCE_NO_CREATE;
    private static final FileProviderSource FILE_PROVIDER_SOURCE;
    private static final Logger LOGGER;
    private final boolean createDirectory;
    
    public DirectoryProviderSource(final boolean createDirectory) {
        this.createDirectory = createDirectory;
    }
    
    @Override
    public List<Path> prepareContext(final Path context) throws IOException {
        if (!Files.isDirectory(context, new LinkOption[0])) {
            if (!this.createDirectory) {
                return List.of();
            }
            Files.createDirectories(context, (FileAttribute<?>[])new FileAttribute[0]);
        }
        final List<Path> files = new ArrayList<Path>();
        this.walkFiles(context, path -> {
            try {
                files.add(DirectoryProviderSource.FILE_PROVIDER_SOURCE.prepareContext(path));
            }
            catch (final IllegalArgumentException ex) {}
            catch (final Exception e) {
                DirectoryProviderSource.LOGGER.error("Error preparing plugin context: " + e.getMessage(), (Throwable)e);
            }
            return;
        });
        if (PluginInitializerManager.instance().pluginRemapper != null) {
            return PluginInitializerManager.instance().pluginRemapper.rewritePluginDirectory(files);
        }
        return files;
    }
    
    @Override
    public void registerProviders(final EntrypointHandler entrypointHandler, final List<Path> context) {
        for (Path path : context) {
            try {
                DirectoryProviderSource.FILE_PROVIDER_SOURCE.registerProviders(entrypointHandler, path);
            }
            catch (final IllegalArgumentException ex) {}
            catch (final Exception e) {
                DirectoryProviderSource.LOGGER.error("Error loading plugin: " + e.getMessage(), (Throwable)e);
            }
        }
    }
    
    private void walkFiles(final Path context, final Consumer<Path> consumer) throws IOException {
        Files.walk(context, 1, FileVisitOption.FOLLOW_LINKS).filter(this::isValidFile).forEach(consumer);
    }
    
    public boolean isValidFile(final Path path) {
        return Files.isRegularFile(path, new LinkOption[0]) && !path.startsWith(".");
    }
    
    static {
        INSTANCE = new DirectoryProviderSource(true);
        INSTANCE_NO_CREATE = new DirectoryProviderSource(false);
        FILE_PROVIDER_SOURCE = new FileProviderSource(xva$0 -> "Directory '%s'".formatted(xva$0), false);
        LOGGER = LogUtils.getClassLogger();
    }
}
