/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.pluginremap;

import com.mojang.logging.LogUtils;
import io.papermc.paper.pluginremap.DebugLogger;
import io.papermc.paper.pluginremap.InsertManifestAttribute;
import io.papermc.paper.pluginremap.PluginRemapper;
import io.papermc.paper.util.AtomicFiles;
import io.papermc.paper.util.MappingEnvironment;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.neoforged.art.api.Renamer;
import net.neoforged.art.api.Transformer;
import net.neoforged.art.internal.RenamerImpl;
import net.neoforged.srgutils.IMappingFile;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.slf4j.Logger;

@DefaultQualifier(value=NonNull.class)
final class ReobfServer {
    private static final Logger LOGGER = LogUtils.getClassLogger();
    private final Path remapClasspathDir;
    private final CompletableFuture<Void> load;
    private static transient /* synthetic */ String HEnxtIYScC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    ReobfServer(Path remapClasspathDir, CompletableFuture<IMappingFile> mappings, Executor executor) {
        this.remapClasspathDir = remapClasspathDir;
        if (this.mappingsChanged()) {
            this.load = mappings.thenAcceptAsync(this::remap, executor);
        } else {
            if (PluginRemapper.DEBUG_LOGGING) {
                LOGGER.info("Have cached reobf server for current mappings.");
            }
            this.load = CompletableFuture.completedFuture(null);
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

    private void remap(IMappingFile mappings) {
        try {
            if (!Files.exists(this.remapClasspathDir, new LinkOption[0])) {
                Files.createDirectories(this.remapClasspathDir, new FileAttribute[0]);
            }
            for (Path file : PluginRemapper.list(this.remapClasspathDir, x$0 -> Files.isRegularFile(x$0, new LinkOption[0]))) {
                Files.delete(file);
            }
        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        LOGGER.info("Remapping server...");
        long startRemap = System.currentTimeMillis();
        try (DebugLogger log = DebugLogger.forOutputFile(this.remappedPath());){
            AtomicFiles.atomicWrite(this.remappedPath(), writeTo -> {
                try (RenamerImpl renamer = (RenamerImpl)Renamer.builder().logger(log).debug(log.debug()).threads(1).add(Transformer.renamerFactory(mappings, false)).add(InsertManifestAttribute.addNamespaceManifestAttribute("spigot")).build();){
                    renamer.run(ReobfServer.serverJar().toFile(), writeTo.toFile(), true);
                }
            });
        }
        catch (Exception ex) {
            throw new RuntimeException("Failed to remap server jar", ex);
        }
        LOGGER.info("Done remapping server in {}ms.", (Object)(System.currentTimeMillis() - startRemap));
    }

    private static Path serverJar() {
        try {
            return Path.of(ReobfServer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        }
        catch (URISyntaxException ex) {
            throw new RuntimeException(ex);
        }
    }
}

