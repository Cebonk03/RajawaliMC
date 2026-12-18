// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import net.minecraft.server.packs.resources.Resource;
import java.util.Optional;
import net.minecraft.server.packs.resources.ResourceProvider;
import java.io.IOException;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import java.util.function.BiConsumer;
import java.util.Objects;
import java.util.HashMap;
import java.util.function.Consumer;
import net.minecraft.resources.Identifier;
import java.util.Iterator;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.minecraft.util.FileUtil;
import java.io.InputStream;
import net.minecraft.server.packs.resources.IoSupplier;
import java.util.Map;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;

public class VanillaPackResources implements PackResources
{
    private static final Logger LOGGER;
    private final PackLocationInfo location;
    private final BuiltInMetadata metadata;
    private final Set<String> namespaces;
    private final List<Path> rootPaths;
    private final Map<PackType, List<Path>> pathsForType;
    
    VanillaPackResources(final PackLocationInfo location, final BuiltInMetadata metadata, final Set<String> namespaces, final List<Path> rootPaths, final Map<PackType, List<Path>> pathsForType) {
        this.location = location;
        this.metadata = metadata;
        this.namespaces = namespaces;
        this.rootPaths = rootPaths;
        this.pathsForType = pathsForType;
    }
    
    @Override
    public IoSupplier<InputStream> getRootResource(final String... elements) {
        FileUtil.validatePath(elements);
        final List<String> list = List.of(elements);
        for (final Path path : this.rootPaths) {
            final Path path2 = FileUtil.resolvePath(path, list);
            if (Files.exists(path2, new LinkOption[0]) && PathPackResources.validatePath(path2)) {
                return IoSupplier.create(path2);
            }
        }
        return null;
    }
    
    public void listRawPaths(final PackType packType, final Identifier packLocation, final Consumer<Path> output) {
        FileUtil.decomposePath(packLocation.getPath()).ifSuccess(elements -> {
            final String namespace = packLocation.getNamespace();
            this.pathsForType.get(packType).iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Path path = iterator.next();
                final Path path2 = path.resolve(namespace);
                output.accept(FileUtil.resolvePath(path2, elements));
            }
        }).ifError(error -> VanillaPackResources.LOGGER.error("Invalid path {}: {}", packLocation, error.message()));
    }
    
    @Override
    public void listResources(final PackType packType, final String namespace, final String path, final ResourceOutput resourceOutput) {
        FileUtil.decomposePath(path).ifSuccess(paths -> {
            final List<Path> list = this.pathsForType.get(packType);
            final int size = list.size();
            if (size == 1) {
                getResources(resourceOutput, namespace, (Path)list.get(0), paths);
            }
            else if (size > 1) {
                final HashMap map = new HashMap<Identifier, IoSupplier<InputStream>>();
                for (int i = 0; i < size - 1; ++i) {
                    final Object obj;
                    Objects.requireNonNull(obj);
                    getResources(obj::putIfAbsent, namespace, (Path)list.get(i), paths);
                }
                final Path path2 = (Path)list.get(size - 1);
                if (map.isEmpty()) {
                    getResources(resourceOutput, namespace, path2, paths);
                }
                else {
                    final Object obj2;
                    Objects.requireNonNull(obj2);
                    getResources(obj2::putIfAbsent, namespace, path2, paths);
                    map.forEach(resourceOutput);
                }
            }
        }).ifError(error -> VanillaPackResources.LOGGER.error("Invalid path {}: {}", path, error.message()));
    }
    
    private static void getResources(final ResourceOutput resourceOutput, final String namespace, final Path root, final List<String> paths) {
        final Path path = root.resolve(namespace);
        PathPackResources.listPath(namespace, path, paths, resourceOutput);
    }
    
    @Override
    public IoSupplier<InputStream> getResource(final PackType packType, final Identifier location) {
        return FileUtil.decomposePath(location.getPath()).mapOrElse(paths -> {
            final String namespace = location.getNamespace();
            this.pathsForType.get(packType).iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Path path = iterator.next();
                final Path path2 = FileUtil.resolvePath(path.resolve(namespace), paths);
                if (Files.exists(path2, new LinkOption[0]) && PathPackResources.validatePath(path2)) {
                    return IoSupplier.create(path2);
                }
            }
            return null;
        }, error -> {
            VanillaPackResources.LOGGER.error("Invalid path {}: {}", location, error.message());
            return null;
        });
    }
    
    @Override
    public Set<String> getNamespaces(final PackType type) {
        return this.namespaces;
    }
    
    @Override
    public <T> T getMetadataSection(final MetadataSectionType<T> type) {
        final IoSupplier<InputStream> rootResource = this.getRootResource("pack.mcmeta");
        if (rootResource != null) {
            try (final InputStream inputStream = rootResource.get()) {
                final T metadataFromStream = AbstractPackResources.getMetadataFromStream(type, inputStream, this.location);
                if (metadataFromStream != null) {
                    final T t = metadataFromStream;
                    if (inputStream != null) {
                        inputStream.close();
                    }
                    return t;
                }
                return this.metadata.get(type);
            }
            catch (final IOException ex) {}
        }
        return this.metadata.get(type);
    }
    
    @Override
    public PackLocationInfo location() {
        return this.location;
    }
    
    @Override
    public void close() {
    }
    
    public ResourceProvider asProvider() {
        return location -> Optional.ofNullable(this.getResource(PackType.CLIENT_RESOURCES, location)).map(ioSupplier -> new Resource(this, ioSupplier));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
