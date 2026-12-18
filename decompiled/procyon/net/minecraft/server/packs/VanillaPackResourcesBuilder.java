// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import com.mojang.logging.LogUtils;
import net.minecraft.util.FileSystemUtil;
import com.google.common.collect.ImmutableMap;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Util;
import java.util.Collection;
import java.util.Arrays;
import java.net.URI;
import java.util.Enumeration;
import java.nio.file.Paths;
import java.net.URL;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.HashSet;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Set;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;
import org.slf4j.Logger;

public class VanillaPackResourcesBuilder
{
    private static final Logger LOGGER;
    public static Consumer<VanillaPackResourcesBuilder> developmentConfig;
    private static final Map<PackType, Path> ROOT_DIR_BY_TYPE;
    private final Set<Path> rootPaths;
    private final Map<PackType, Set<Path>> pathsForType;
    private BuiltInMetadata metadata;
    private final Set<String> namespaces;
    
    public VanillaPackResourcesBuilder() {
        this.rootPaths = new LinkedHashSet<Path>();
        this.pathsForType = new EnumMap<PackType, Set<Path>>(PackType.class);
        this.metadata = BuiltInMetadata.of();
        this.namespaces = new HashSet<String>();
    }
    
    private boolean validateDirPath(final Path path) {
        if (!Files.exists(path, new LinkOption[0])) {
            return false;
        }
        if (!Files.isDirectory(path, new LinkOption[0])) {
            throw new IllegalArgumentException("Path " + String.valueOf(path.toAbsolutePath()) + " is not directory");
        }
        return true;
    }
    
    private void pushRootPath(final Path rootPath) {
        if (this.validateDirPath(rootPath)) {
            this.rootPaths.add(rootPath);
        }
    }
    
    private void pushPathForType(final PackType packType, final Path path) {
        if (this.validateDirPath(path)) {
            this.pathsForType.computeIfAbsent(packType, type -> new LinkedHashSet()).add(path);
        }
    }
    
    public VanillaPackResourcesBuilder pushJarResources() {
        VanillaPackResourcesBuilder.ROOT_DIR_BY_TYPE.forEach((packType, path) -> {
            this.pushRootPath(path.getParent());
            this.pushPathForType(packType, path);
            return;
        });
        return this;
    }
    
    public VanillaPackResourcesBuilder pushClasspathResources(final PackType packType, final Class<?> clazz) {
        Enumeration<URL> enumeration = null;
        try {
            enumeration = clazz.getClassLoader().getResources(packType.getDirectory());
        }
        catch (final IOException ex) {}
        while (enumeration != null && enumeration.hasMoreElements()) {
            final URL url = enumeration.nextElement();
            try {
                final URI uri = url.toURI();
                if (!"file".equals(uri.getScheme())) {
                    continue;
                }
                final Path path = Paths.get(uri);
                this.pushRootPath(path.getParent());
                this.pushPathForType(packType, path);
            }
            catch (final Exception var7) {
                VanillaPackResourcesBuilder.LOGGER.error("Failed to extract path from {}", url, var7);
            }
        }
        return this;
    }
    
    public VanillaPackResourcesBuilder applyDevelopmentConfig() {
        VanillaPackResourcesBuilder.developmentConfig.accept(this);
        return this;
    }
    
    public VanillaPackResourcesBuilder pushUniversalPath(final Path path) {
        this.pushRootPath(path);
        for (final PackType packType : PackType.values()) {
            this.pushPathForType(packType, path.resolve(packType.getDirectory()));
        }
        return this;
    }
    
    public VanillaPackResourcesBuilder pushAssetPath(final PackType packType, final Path path) {
        this.pushRootPath(path);
        this.pushPathForType(packType, path);
        return this;
    }
    
    public VanillaPackResourcesBuilder setMetadata(final BuiltInMetadata metadata) {
        this.metadata = metadata;
        return this;
    }
    
    public VanillaPackResourcesBuilder exposeNamespace(final String... namespaces) {
        this.namespaces.addAll(Arrays.asList(namespaces));
        return this;
    }
    
    public VanillaPackResources build(final PackLocationInfo location) {
        return new VanillaPackResources(location, this.metadata, Set.copyOf((Collection<? extends String>)this.namespaces), copyAndReverse(this.rootPaths), Util.makeEnumMap(PackType.class, packType -> copyAndReverse(this.pathsForType.getOrDefault(packType, Set.of()))));
    }
    
    private static List<Path> copyAndReverse(final Collection<Path> paths) {
        final List<Path> list = new ArrayList<Path>(paths);
        Collections.reverse(list);
        return List.copyOf((Collection<? extends Path>)list);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        VanillaPackResourcesBuilder.developmentConfig = (builder -> {});
        ROOT_DIR_BY_TYPE = Util.make(() -> {
            synchronized (VanillaPackResources.class) {
                final ImmutableMap.Builder<PackType, Path> builder = ImmutableMap.builder();
                PackType.values();
                final PackType[] array;
                int i = 0;
                for (int length = array.length; i < length; ++i) {
                    final PackType packType = array[i];
                    final String string = "/" + packType.getDirectory() + "/.mcassetsroot";
                    final URL resource = VanillaPackResources.class.getResource(string);
                    if (resource == null) {
                        VanillaPackResourcesBuilder.LOGGER.error("File {} does not exist in classpath", string);
                    }
                    else {
                        try {
                            final URI uri = resource.toURI();
                            final String scheme = uri.getScheme();
                            if (!"jar".equals(scheme) && !"file".equals(scheme)) {
                                VanillaPackResourcesBuilder.LOGGER.warn("Assets URL '{}' uses unexpected schema", uri);
                            }
                            final Path path = FileSystemUtil.safeGetPath(uri);
                            builder.put(packType, path.getParent());
                        }
                        catch (final Exception var12) {
                            VanillaPackResourcesBuilder.LOGGER.error("Couldn't resolve path to vanilla assets", var12);
                        }
                    }
                }
                return builder.build();
            }
        });
    }
}
