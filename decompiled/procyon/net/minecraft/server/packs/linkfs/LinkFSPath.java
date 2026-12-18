// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.linkfs;

import java.util.function.Function;
import java.nio.file.FileSystem;
import java.nio.file.NoSuchFileException;
import java.nio.file.ReadOnlyFileSystemException;
import java.nio.file.attribute.FileTime;
import java.io.IOException;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.ProviderMismatchException;
import com.google.common.base.Joiner;
import java.util.Objects;
import java.nio.file.WatchKey;
import java.nio.file.WatchEvent;
import java.nio.file.WatchService;
import java.nio.file.LinkOption;
import java.net.URISyntaxException;
import java.net.URI;
import java.util.Iterator;
import com.google.common.collect.ImmutableList;
import java.io.File;
import java.util.List;
import java.util.Comparator;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.Path;

class LinkFSPath implements Path
{
    private static final BasicFileAttributes DIRECTORY_ATTRIBUTES;
    private static final BasicFileAttributes FILE_ATTRIBUTES;
    private static final Comparator<LinkFSPath> PATH_COMPARATOR;
    private final String name;
    private final LinkFileSystem fileSystem;
    private final LinkFSPath parent;
    private List<String> pathToRoot;
    private String pathString;
    private final PathContents pathContents;
    
    public LinkFSPath(final LinkFileSystem fileSystem, final String name, final LinkFSPath parent, final PathContents pathContents) {
        this.fileSystem = fileSystem;
        this.name = name;
        this.parent = parent;
        this.pathContents = pathContents;
    }
    
    private LinkFSPath createRelativePath(final LinkFSPath parent, final String name) {
        return new LinkFSPath(this.fileSystem, name, parent, PathContents.RELATIVE);
    }
    
    @Override
    public LinkFileSystem getFileSystem() {
        return this.fileSystem;
    }
    
    @Override
    public boolean isAbsolute() {
        return this.pathContents != PathContents.RELATIVE;
    }
    
    @Override
    public File toFile() {
        final PathContents pathContents = this.pathContents;
        if (pathContents instanceof final PathContents.FileContents fileContents) {
            return fileContents.contents().toFile();
        }
        throw new UnsupportedOperationException("Path " + this.pathToString() + " does not represent file");
    }
    
    @Override
    public LinkFSPath getRoot() {
        return this.isAbsolute() ? this.fileSystem.rootPath() : null;
    }
    
    @Override
    public LinkFSPath getFileName() {
        return this.createRelativePath(null, this.name);
    }
    
    @Override
    public LinkFSPath getParent() {
        return this.parent;
    }
    
    @Override
    public int getNameCount() {
        return this.pathToRoot().size();
    }
    
    private List<String> pathToRoot() {
        if (this.name.isEmpty()) {
            return List.of();
        }
        if (this.pathToRoot == null) {
            final ImmutableList.Builder<String> builder = ImmutableList.builder();
            if (this.parent != null) {
                builder.addAll(this.parent.pathToRoot());
            }
            builder.add(this.name);
            this.pathToRoot = builder.build();
        }
        return this.pathToRoot;
    }
    
    @Override
    public LinkFSPath getName(final int index) {
        final List<String> list = this.pathToRoot();
        if (index >= 0 && index < list.size()) {
            return this.createRelativePath(null, list.get(index));
        }
        throw new IllegalArgumentException("Invalid index: " + index);
    }
    
    @Override
    public LinkFSPath subpath(final int start, final int end) {
        final List<String> list = this.pathToRoot();
        if (start >= 0 && end <= list.size() && start < end) {
            LinkFSPath linkFsPath = null;
            for (int i = start; i < end; ++i) {
                linkFsPath = this.createRelativePath(linkFsPath, list.get(i));
            }
            return linkFsPath;
        }
        throw new IllegalArgumentException();
    }
    
    @Override
    public boolean startsWith(final Path path) {
        if (path.isAbsolute() != this.isAbsolute()) {
            return false;
        }
        if (!(path instanceof LinkFSPath)) {
            return false;
        }
        final LinkFSPath linkFsPath = (LinkFSPath)path;
        if (linkFsPath.fileSystem != this.fileSystem) {
            return false;
        }
        final List<String> list = this.pathToRoot();
        final List<String> list2 = linkFsPath.pathToRoot();
        final int size = list2.size();
        if (size > list.size()) {
            return false;
        }
        for (int i = 0; i < size; ++i) {
            if (!list2.get(i).equals(list.get(i))) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean endsWith(final Path path) {
        if (path.isAbsolute() && !this.isAbsolute()) {
            return false;
        }
        if (!(path instanceof LinkFSPath)) {
            return false;
        }
        final LinkFSPath linkFsPath = (LinkFSPath)path;
        if (linkFsPath.fileSystem != this.fileSystem) {
            return false;
        }
        final List<String> list = this.pathToRoot();
        final List<String> list2 = linkFsPath.pathToRoot();
        final int size = list2.size();
        final int i = list.size() - size;
        if (i < 0) {
            return false;
        }
        for (int i2 = size - 1; i2 >= 0; --i2) {
            if (!list2.get(i2).equals(list.get(i + i2))) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public LinkFSPath normalize() {
        return this;
    }
    
    @Override
    public LinkFSPath resolve(final Path path) {
        final LinkFSPath linkFsPath = this.toLinkPath(path);
        return path.isAbsolute() ? linkFsPath : this.resolve(linkFsPath.pathToRoot());
    }
    
    private LinkFSPath resolve(final List<String> names) {
        LinkFSPath linkFsPath = this;
        for (final String string : names) {
            linkFsPath = linkFsPath.resolveName(string);
        }
        return linkFsPath;
    }
    
    LinkFSPath resolveName(final String name) {
        if (isRelativeOrMissing(this.pathContents)) {
            return new LinkFSPath(this.fileSystem, name, this, this.pathContents);
        }
        final PathContents pathContents = this.pathContents;
        if (pathContents instanceof final PathContents.DirectoryContents directoryContents) {
            final LinkFSPath linkFsPath = directoryContents.children().get(name);
            return (linkFsPath != null) ? linkFsPath : new LinkFSPath(this.fileSystem, name, this, PathContents.MISSING);
        }
        if (this.pathContents instanceof PathContents.FileContents) {
            return new LinkFSPath(this.fileSystem, name, this, PathContents.MISSING);
        }
        throw new AssertionError((Object)"All content types should be already handled");
    }
    
    private static boolean isRelativeOrMissing(final PathContents pathContents) {
        return pathContents == PathContents.MISSING || pathContents == PathContents.RELATIVE;
    }
    
    @Override
    public LinkFSPath relativize(final Path path) {
        final LinkFSPath linkFsPath = this.toLinkPath(path);
        if (this.isAbsolute() != linkFsPath.isAbsolute()) {
            throw new IllegalArgumentException("absolute mismatch");
        }
        final List<String> list = this.pathToRoot();
        final List<String> list2 = linkFsPath.pathToRoot();
        if (list.size() >= list2.size()) {
            throw new IllegalArgumentException();
        }
        for (int i = 0; i < list.size(); ++i) {
            if (!list.get(i).equals(list2.get(i))) {
                throw new IllegalArgumentException();
            }
        }
        return linkFsPath.subpath(list.size(), list2.size());
    }
    
    @Override
    public URI toUri() {
        try {
            return new URI("x-mc-link", this.fileSystem.store().name(), this.pathToString(), null);
        }
        catch (final URISyntaxException var2) {
            throw new AssertionError("Failed to create URI", var2);
        }
    }
    
    @Override
    public LinkFSPath toAbsolutePath() {
        return this.isAbsolute() ? this : this.fileSystem.rootPath().resolve((Path)this);
    }
    
    @Override
    public LinkFSPath toRealPath(final LinkOption... options) {
        return this.toAbsolutePath();
    }
    
    @Override
    public WatchKey register(final WatchService watcher, final WatchEvent.Kind<?>[] events, final WatchEvent.Modifier... modifiers) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public int compareTo(final Path other) {
        final LinkFSPath linkFsPath = this.toLinkPath(other);
        return LinkFSPath.PATH_COMPARATOR.compare(this, linkFsPath);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof LinkFSPath)) {
            return false;
        }
        final LinkFSPath linkFsPath = (LinkFSPath)other;
        if (this.fileSystem != linkFsPath.fileSystem) {
            return false;
        }
        final boolean hasRealContents = this.hasRealContents();
        return hasRealContents == linkFsPath.hasRealContents() && (hasRealContents ? (this.pathContents == linkFsPath.pathContents) : (Objects.equals(this.parent, linkFsPath.parent) && Objects.equals(this.name, linkFsPath.name)));
    }
    
    private boolean hasRealContents() {
        return !isRelativeOrMissing(this.pathContents);
    }
    
    @Override
    public int hashCode() {
        return this.hasRealContents() ? this.pathContents.hashCode() : this.name.hashCode();
    }
    
    @Override
    public String toString() {
        return this.pathToString();
    }
    
    private String pathToString() {
        if (this.pathString == null) {
            final StringBuilder stringBuilder = new StringBuilder();
            if (this.isAbsolute()) {
                stringBuilder.append("/");
            }
            Joiner.on("/").appendTo(stringBuilder, (Iterable<?>)this.pathToRoot());
            this.pathString = stringBuilder.toString();
        }
        return this.pathString;
    }
    
    private LinkFSPath toLinkPath(final Path path) {
        if (path == null) {
            throw new NullPointerException();
        }
        if (path instanceof final LinkFSPath linkFsPath) {
            if (linkFsPath.fileSystem == this.fileSystem) {
                return linkFsPath;
            }
        }
        throw new ProviderMismatchException();
    }
    
    public boolean exists() {
        return this.hasRealContents();
    }
    
    public Path getTargetPath() {
        final PathContents pathContents = this.pathContents;
        Path contents;
        if (pathContents instanceof final PathContents.FileContents fileContents) {
            contents = fileContents.contents();
        }
        else {
            contents = null;
        }
        return contents;
    }
    
    public PathContents.DirectoryContents getDirectoryContents() {
        final PathContents pathContents = this.pathContents;
        PathContents.DirectoryContents directoryContents2;
        if (pathContents instanceof final PathContents.DirectoryContents directoryContents3) {
            final PathContents.DirectoryContents directoryContents = directoryContents2 = directoryContents3;
        }
        else {
            directoryContents2 = null;
        }
        return directoryContents2;
    }
    
    public BasicFileAttributeView getBasicAttributeView() {
        return new BasicFileAttributeView() {
            @Override
            public String name() {
                return "basic";
            }
            
            @Override
            public BasicFileAttributes readAttributes() throws IOException {
                return LinkFSPath.this.getBasicAttributes();
            }
            
            @Override
            public void setTimes(final FileTime lastModifiedTime, final FileTime lastAccessTime, final FileTime createTime) {
                throw new ReadOnlyFileSystemException();
            }
        };
    }
    
    public BasicFileAttributes getBasicAttributes() throws IOException {
        if (this.pathContents instanceof PathContents.DirectoryContents) {
            return LinkFSPath.DIRECTORY_ATTRIBUTES;
        }
        if (this.pathContents instanceof PathContents.FileContents) {
            return LinkFSPath.FILE_ATTRIBUTES;
        }
        throw new NoSuchFileException(this.pathToString());
    }
    
    static {
        DIRECTORY_ATTRIBUTES = new DummyFileAttributes() {
            @Override
            public boolean isRegularFile() {
                return false;
            }
            
            @Override
            public boolean isDirectory() {
                return true;
            }
        };
        FILE_ATTRIBUTES = new DummyFileAttributes() {
            @Override
            public boolean isRegularFile() {
                return true;
            }
            
            @Override
            public boolean isDirectory() {
                return false;
            }
        };
        PATH_COMPARATOR = Comparator.comparing((Function<? super LinkFSPath, ? extends Comparable>)LinkFSPath::pathToString);
    }
}
