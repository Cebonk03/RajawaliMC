// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.pluginremap;

import com.mojang.logging.LogUtils;
import net.neoforged.art.api.Transformer;
import net.neoforged.art.api.Renamer;
import net.neoforged.art.internal.RenamerImpl;
import java.net.URISyntaxException;
import java.util.Iterator;
import org.spongepowered.configurate.util.CheckedConsumer;
import io.papermc.paper.util.AtomicFiles;
import java.io.IOException;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import io.papermc.paper.util.MappingEnvironment;
import java.util.function.Consumer;
import java.util.concurrent.Executor;
import net.neoforged.srgutils.IMappingFile;
import java.util.concurrent.CompletableFuture;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
final class ReobfServer
{
    private static final Logger LOGGER;
    private final Path remapClasspathDir;
    private final CompletableFuture<Void> load;
    
    ReobfServer(final Path remapClasspathDir, final CompletableFuture<IMappingFile> mappings, final Executor executor) {
        this.remapClasspathDir = remapClasspathDir;
        if (this.mappingsChanged()) {
            this.load = mappings.thenAcceptAsync((Consumer<? super IMappingFile>)this::remap, executor);
        }
        else {
            if (PluginRemapper.DEBUG_LOGGING) {
                ReobfServer.LOGGER.info("Have cached reobf server for current mappings.");
            }
            this.load = CompletableFuture.completedFuture((Void)null);
        }
    }
    
    CompletableFuture<Path> remapped() {
        return this.load.thenApply($ -> this.remappedPath());
    }
    
    private Path remappedPath() {
        return this.remapClasspathDir.resolve(MappingEnvironment.mappingsHash() + ".jar");
    }
    
    private boolean mappingsChanged() {
        return !Files.exists(this.remappedPath(), new LinkOption[0]);
    }
    
    private void remap(final IMappingFile mappings) {
        try {
            if (!Files.exists(this.remapClasspathDir, new LinkOption[0])) {
                Files.createDirectories(this.remapClasspathDir, (FileAttribute<?>[])new FileAttribute[0]);
            }
            for (final Path file : PluginRemapper.list(this.remapClasspathDir, x$0 -> Files.isRegularFile(x$0, new LinkOption[0]))) {
                Files.delete(file);
            }
        }
        catch (final IOException ex) {
            throw new RuntimeException(ex);
        }
        ReobfServer.LOGGER.info("Remapping server...");
        final long startRemap = System.currentTimeMillis();
        try (final DebugLogger log = DebugLogger.forOutputFile(this.remappedPath())) {
            AtomicFiles.atomicWrite(this.remappedPath(), (CheckedConsumer<Path, IOException>)(writeTo -> {
                try (final RenamerImpl renamer = (RenamerImpl)Renamer.builder().logger(log).debug(log.debug()).threads(1).add(Transformer.renamerFactory(mappings, false)).add(InsertManifestAttribute.addNamespaceManifestAttribute("spigot")).build()) {
                    renamer.run(serverJar().toFile(), writeTo.toFile(), true);
                }
            }));
        }
        catch (final Exception ex2) {
            throw new RuntimeException("Failed to remap server jar", ex2);
        }
        ReobfServer.LOGGER.info("Done remapping server in {}ms.", (Object)(System.currentTimeMillis() - startRemap));
    }
    
    private static Path serverJar() {
        try {
            return Path.of(ReobfServer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        }
        catch (final URISyntaxException ex) {
            throw new RuntimeException(ex);
        }
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
    }
}
