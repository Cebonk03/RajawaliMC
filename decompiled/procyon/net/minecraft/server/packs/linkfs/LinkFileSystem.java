// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.linkfs;

import java.util.HashMap;
import java.nio.file.WatchService;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.nio.file.PathMatcher;
import java.util.Iterator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.List;
import java.nio.file.Path;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.nio.file.spi.FileSystemProvider;
import java.nio.file.FileStore;
import com.google.common.base.Splitter;
import java.util.Set;
import java.nio.file.FileSystem;

public class LinkFileSystem extends FileSystem
{
    private static final Set<String> VIEWS;
    public static final String PATH_SEPARATOR = "/";
    private static final Splitter PATH_SPLITTER;
    private final FileStore store;
    private final FileSystemProvider provider;
    private final LinkFSPath root;
    
    LinkFileSystem(final String name, final DirectoryEntry root) {
        this.provider = new LinkFSProvider();
        this.store = new LinkFSFileStore(name);
        this.root = buildPath(root, this, "", null);
    }
    
    private static LinkFSPath buildPath(final DirectoryEntry directory, final LinkFileSystem fileSystem, final String name, final LinkFSPath parent) {
        final Object2ObjectOpenHashMap<String, LinkFSPath> map = new Object2ObjectOpenHashMap<String, LinkFSPath>();
        final LinkFSPath linkFsPath = new LinkFSPath(fileSystem, name, parent, new PathContents.DirectoryContents(map));
        directory.files.forEach((fileName, path) -> {
            new LinkFSPath(fileSystem, fileName, linkFsPath, new PathContents.FileContents(path));
            final LinkFSPath v;
            map.put(fileName, v);
            return;
        });
        directory.children.forEach((fileName, directory1) -> map.put(fileName, buildPath(directory1, fileSystem, fileName, linkFsPath)));
        map.trim();
        return linkFsPath;
    }
    
    @Override
    public FileSystemProvider provider() {
        return this.provider;
    }
    
    @Override
    public void close() {
    }
    
    @Override
    public boolean isOpen() {
        return true;
    }
    
    @Override
    public boolean isReadOnly() {
        return true;
    }
    
    @Override
    public String getSeparator() {
        return "/";
    }
    
    @Override
    public Iterable<Path> getRootDirectories() {
        return (Iterable<Path>)List.of(this.root);
    }
    
    @Override
    public Iterable<FileStore> getFileStores() {
        return List.of(this.store);
    }
    
    @Override
    public Set<String> supportedFileAttributeViews() {
        return LinkFileSystem.VIEWS;
    }
    
    @Override
    public Path getPath(final String first, final String... more) {
        Stream<String> stream = Stream.of(first);
        if (more.length > 0) {
            stream = Stream.concat((Stream<? extends String>)stream, (Stream<? extends String>)Stream.of((T[])more));
        }
        final String string = stream.collect(Collectors.joining("/"));
        if (string.equals("/")) {
            return this.root;
        }
        if (string.startsWith("/")) {
            LinkFSPath linkFsPath = this.root;
            for (final String string2 : LinkFileSystem.PATH_SPLITTER.split(string.substring(1))) {
                if (string2.isEmpty()) {
                    throw new IllegalArgumentException("Empty paths not allowed");
                }
                linkFsPath = linkFsPath.resolveName(string2);
            }
            return linkFsPath;
        }
        LinkFSPath linkFsPath = null;
        for (final String string2 : LinkFileSystem.PATH_SPLITTER.split(string)) {
            if (string2.isEmpty()) {
                throw new IllegalArgumentException("Empty paths not allowed");
            }
            linkFsPath = new LinkFSPath(this, string2, linkFsPath, PathContents.RELATIVE);
        }
        if (linkFsPath == null) {
            throw new IllegalArgumentException("Empty paths not allowed");
        }
        return linkFsPath;
    }
    
    @Override
    public PathMatcher getPathMatcher(final String syntaxAndPattern) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public UserPrincipalLookupService getUserPrincipalLookupService() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public WatchService newWatchService() {
        throw new UnsupportedOperationException();
    }
    
    public FileStore store() {
        return this.store;
    }
    
    public LinkFSPath rootPath() {
        return this.root;
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    static {
        VIEWS = Set.of("basic");
        PATH_SPLITTER = Splitter.on('/');
    }
    
    public static class Builder
    {
        private final DirectoryEntry root;
        
        public Builder() {
            this.root = new DirectoryEntry();
        }
        
        public Builder put(final List<String> pathString, final String fileName, final Path filePath) {
            DirectoryEntry directoryEntry = this.root;
            for (final String string : pathString) {
                directoryEntry = directoryEntry.children.computeIfAbsent(string, string1 -> new DirectoryEntry());
            }
            directoryEntry.files.put(fileName, filePath);
            return this;
        }
        
        public Builder put(final List<String> pathString, final Path filePath) {
            if (pathString.isEmpty()) {
                throw new IllegalArgumentException("Path can't be empty");
            }
            final int i = pathString.size() - 1;
            return this.put(pathString.subList(0, i), pathString.get(i), filePath);
        }
        
        public FileSystem build(final String name) {
            return new LinkFileSystem(name, this.root);
        }
    }
    
    record DirectoryEntry(Map<String, DirectoryEntry> children, Map<String, Path> files) {
        public DirectoryEntry {
            this(new HashMap<String, DirectoryEntry>(), new HashMap<String, Path>());
        }
    }
}
