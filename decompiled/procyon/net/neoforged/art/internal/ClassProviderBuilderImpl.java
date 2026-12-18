// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.util.stream.Stream;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Optional;
import java.nio.file.Path;
import java.util.Map;
import java.nio.file.FileSystem;
import java.util.List;
import net.neoforged.art.api.ClassProvider;

public class ClassProviderBuilderImpl implements ClassProvider.Builder
{
    private final List<FileSystem> fileSystems;
    private final Map<String, Path> sources;
    private final Map<String, Optional<? extends ClassProvider.IClassInfo>> classInfos;
    private boolean cacheAll;
    
    public ClassProviderBuilderImpl() {
        this.fileSystems = new ArrayList<FileSystem>();
        this.sources = new HashMap<String, Path>();
        this.classInfos = new ConcurrentHashMap<String, Optional<? extends ClassProvider.IClassInfo>>();
        this.cacheAll = false;
    }
    
    @Override
    public ClassProvider.Builder addLibrary(final Path path) {
        try {
            Path libraryDir;
            if (Files.isDirectory(path, new LinkOption[0])) {
                libraryDir = path;
            }
            else {
                if (!Files.isRegularFile(path, new LinkOption[0])) {
                    return this;
                }
                final FileSystem zipFs = FileSystems.newFileSystem(path, (ClassLoader)null);
                this.fileSystems.add(zipFs);
                libraryDir = zipFs.getPath("/", new String[0]);
            }
            try (final Stream<Path> walker = Files.walk(libraryDir, new FileVisitOption[0])) {
                walker.forEach(fullPath -> {
                    final Path relativePath = libraryDir.relativize(fullPath);
                    final String pathName = relativePath.toString().replace('\\', '/');
                    if (!pathName.endsWith(".class") || pathName.startsWith("META-INF")) {
                        return;
                    }
                    else {
                        this.sources.putIfAbsent(pathName.substring(0, pathName.length() - 6), fullPath);
                        return;
                    }
                });
            }
        }
        catch (final IOException e) {
            throw new RuntimeException("Could not add library: " + path.toAbsolutePath(), e);
        }
        return this;
    }
    
    @Override
    public ClassProvider.Builder addClass(final String name, final byte[] value) {
        this.classInfos.computeIfAbsent(name, k -> Optional.of(new ClassProviderImpl.ClassInfo(value)));
        return this;
    }
    
    @Override
    public ClassProvider.Builder shouldCacheAll(final boolean value) {
        this.cacheAll = value;
        return this;
    }
    
    @Override
    public ClassProvider build() {
        return new ClassProviderImpl(this.fileSystems, this.sources, this.classInfos, this.cacheAll);
    }
}
