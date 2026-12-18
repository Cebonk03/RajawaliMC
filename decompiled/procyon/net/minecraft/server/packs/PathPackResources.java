// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import java.util.ArrayList;
import net.minecraft.server.packs.repository.Pack;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.util.Iterator;
import java.nio.file.DirectoryStream;
import com.google.common.collect.Sets;
import java.util.Set;
import org.apache.commons.lang3.StringUtils;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.stream.Stream;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import net.minecraft.util.Util;
import java.util.Locale;
import java.nio.file.FileVisitOption;
import net.minecraft.resources.Identifier;
import java.io.IOException;
import java.nio.file.FileSystems;
import net.minecraft.SharedConstants;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.List;
import net.minecraft.util.FileUtil;
import java.io.InputStream;
import net.minecraft.server.packs.resources.IoSupplier;
import java.nio.file.Path;
import com.google.common.base.Joiner;
import org.slf4j.Logger;

public class PathPackResources extends AbstractPackResources
{
    private static final Logger LOGGER;
    private static final Joiner PATH_JOINER;
    private final Path root;
    
    public PathPackResources(final PackLocationInfo location, final Path root) {
        super(location);
        this.root = root;
    }
    
    @Override
    public IoSupplier<InputStream> getRootResource(final String... elements) {
        FileUtil.validatePath(elements);
        final Path path = FileUtil.resolvePath(this.root, List.of(elements));
        return Files.exists(path, new LinkOption[0]) ? IoSupplier.create(path) : null;
    }
    
    public static boolean validatePath(final Path path) {
        if (!SharedConstants.DEBUG_VALIDATE_RESOURCE_PATH_CASE) {
            return true;
        }
        if (path.getFileSystem() != FileSystems.getDefault()) {
            return true;
        }
        try {
            return path.toRealPath(new LinkOption[0]).endsWith(path);
        }
        catch (final IOException var2) {
            PathPackResources.LOGGER.warn("Failed to resolve real path for {}", path, var2);
            return false;
        }
    }
    
    @Override
    public IoSupplier<InputStream> getResource(final PackType packType, final Identifier location) {
        final Path path = this.root.resolve(packType.getDirectory()).resolve(location.getNamespace());
        return getResource(location, path);
    }
    
    public static IoSupplier<InputStream> getResource(final Identifier location, final Path path) {
        return FileUtil.decomposePath(location.getPath()).mapOrElse(elements -> {
            final Path path2 = FileUtil.resolvePath(path, elements);
            return returnFileIfExists(path2);
        }, error -> {
            PathPackResources.LOGGER.error("Invalid path {}: {}", location, error.message());
            return null;
        });
    }
    
    private static IoSupplier<InputStream> returnFileIfExists(final Path path) {
        return (Files.exists(path, new LinkOption[0]) && validatePath(path)) ? IoSupplier.create(path) : null;
    }
    
    @Override
    public void listResources(final PackType packType, final String namespace, final String path, final PackResources.ResourceOutput resourceOutput) {
        FileUtil.decomposePath(path).ifSuccess(tets -> {
            final Path path2 = this.root.resolve(packType.getDirectory()).resolve(namespace);
            listPath(namespace, path2, tets, resourceOutput);
        }).ifError(error -> PathPackResources.LOGGER.error("Invalid path {}: {}", path, error.message()));
    }
    
    public static void listPath(final String namespace, final Path namespacePath, final List<String> decomposedPath, final PackResources.ResourceOutput resourceOutput) {
        final Path path = FileUtil.resolvePath(namespacePath, decomposedPath);
        try (final Stream<Path> stream = Files.find(path, Integer.MAX_VALUE, PathPackResources::isRegularFile, new FileVisitOption[0])) {
            stream.forEach(path1 -> {
                final String string = PathPackResources.PATH_JOINER.join(namespacePath.relativize(path1));
                final Identifier identifier = Identifier.tryBuild(namespace, string);
                if (identifier == null) {
                    Util.logAndPauseIfInIde(String.format(Locale.ROOT, "Invalid path in pack: %s:%s, ignoring", namespace, string));
                }
                else {
                    resourceOutput.accept(identifier, IoSupplier.create(path1));
                }
                return;
            });
        }
        catch (final NotDirectoryException | NoSuchFileException ex) {}
        catch (final IOException var11) {
            PathPackResources.LOGGER.error("Failed to list path {}", path, var11);
        }
    }
    
    private static boolean isRegularFile(final Path path, final BasicFileAttributes attributes) {
        return SharedConstants.IS_RUNNING_IN_IDE ? (attributes.isRegularFile() && !StringUtils.equalsIgnoreCase(path.getFileName().toString(), ".ds_store")) : attributes.isRegularFile();
    }
    
    @Override
    public Set<String> getNamespaces(final PackType type) {
        final Set<String> set = (Set<String>)Sets.newHashSet();
        final Path path = this.root.resolve(type.getDirectory());
        try (final DirectoryStream<Path> directoryStream = Files.newDirectoryStream(path)) {
            for (final Path path2 : directoryStream) {
                final String string = path2.getFileName().toString();
                if (!Files.isDirectory(path2, new LinkOption[0])) {
                    PathPackResources.LOGGER.error("Invalid directory entry: {} in {}.", string, this.root, new NotDirectoryException(string));
                }
                else if (Identifier.isValidNamespace(string)) {
                    set.add(string);
                }
                else {
                    PathPackResources.LOGGER.warn("Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring", string, this.root);
                }
            }
        }
        catch (final NotDirectoryException | NoSuchFileException ex) {}
        catch (final IOException var11) {
            PathPackResources.LOGGER.error("Failed to list path {}", path, var11);
        }
        return set;
    }
    
    @Override
    public void close() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        PATH_JOINER = Joiner.on("/");
    }
    
    public static class PathResourcesSupplier implements Pack.ResourcesSupplier
    {
        private final Path content;
        
        public PathResourcesSupplier(final Path content) {
            this.content = content;
        }
        
        @Override
        public PackResources openPrimary(final PackLocationInfo location) {
            return new PathPackResources(location, this.content);
        }
        
        @Override
        public PackResources openFull(final PackLocationInfo location, final Pack.Metadata metadata) {
            final PackResources packResources = this.openPrimary(location);
            final List<String> list = metadata.overlays();
            if (list.isEmpty()) {
                return packResources;
            }
            final List<PackResources> list2 = new ArrayList<PackResources>(list.size());
            for (final String string : list) {
                final Path path = this.content.resolve(string);
                list2.add(new PathPackResources(location, path));
            }
            return new CompositePackResources(packResources, list2);
        }
    }
}
