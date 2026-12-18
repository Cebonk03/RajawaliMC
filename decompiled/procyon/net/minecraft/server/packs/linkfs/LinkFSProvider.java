// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.linkfs;

import java.nio.file.ProviderMismatchException;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.FileAttributeView;
import java.nio.file.LinkOption;
import java.nio.file.AccessDeniedException;
import java.nio.file.AccessMode;
import java.nio.file.FileStore;
import java.nio.file.CopyOption;
import java.nio.file.ReadOnlyFileSystemException;
import java.nio.file.DirectoryIteratorException;
import java.util.Iterator;
import java.nio.file.NotDirectoryException;
import java.nio.file.DirectoryStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.StandardOpenOption;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.OpenOption;
import java.util.Set;
import java.nio.file.Path;
import java.nio.file.FileSystem;
import java.util.Map;
import java.net.URI;
import java.nio.file.spi.FileSystemProvider;

class LinkFSProvider extends FileSystemProvider
{
    public static final String SCHEME = "x-mc-link";
    
    @Override
    public String getScheme() {
        return "x-mc-link";
    }
    
    @Override
    public FileSystem newFileSystem(final URI uri, final Map<String, ?> environment) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public FileSystem getFileSystem(final URI uri) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public Path getPath(final URI uri) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public SeekableByteChannel newByteChannel(final Path path, final Set<? extends OpenOption> options, final FileAttribute<?>... attributes) throws IOException {
        if (options.contains(StandardOpenOption.CREATE_NEW) || options.contains(StandardOpenOption.CREATE) || options.contains(StandardOpenOption.APPEND) || options.contains(StandardOpenOption.WRITE)) {
            throw new UnsupportedOperationException();
        }
        final Path targetPath = toLinkPath(path).toAbsolutePath().getTargetPath();
        if (targetPath == null) {
            throw new NoSuchFileException(path.toString());
        }
        return Files.newByteChannel(targetPath, options, attributes);
    }
    
    @Override
    public DirectoryStream<Path> newDirectoryStream(final Path directory, final DirectoryStream.Filter<? super Path> filter) throws IOException {
        final PathContents.DirectoryContents directoryContents = toLinkPath(directory).toAbsolutePath().getDirectoryContents();
        if (directoryContents == null) {
            throw new NotDirectoryException(directory.toString());
        }
        return new DirectoryStream<Path>(this) {
            @Override
            public Iterator<Path> iterator() {
                return directoryContents.children().values().stream().filter(path -> {
                    final Object val$filter = filter;
                    try {
                        return filter.accept(path);
                    }
                    catch (final IOException var3) {
                        throw new DirectoryIteratorException(var3);
                    }
                }).map(path -> path).iterator();
            }
            
            @Override
            public void close() {
            }
        };
    }
    
    @Override
    public void createDirectory(final Path path, final FileAttribute<?>... attributes) {
        throw new ReadOnlyFileSystemException();
    }
    
    @Override
    public void delete(final Path path) {
        throw new ReadOnlyFileSystemException();
    }
    
    @Override
    public void copy(final Path source, final Path target, final CopyOption... options) {
        throw new ReadOnlyFileSystemException();
    }
    
    @Override
    public void move(final Path source, final Path target, final CopyOption... options) {
        throw new ReadOnlyFileSystemException();
    }
    
    @Override
    public boolean isSameFile(final Path path, final Path path2) {
        return path instanceof LinkFSPath && path2 instanceof LinkFSPath && path.equals(path2);
    }
    
    @Override
    public boolean isHidden(final Path path) {
        return false;
    }
    
    @Override
    public FileStore getFileStore(final Path path) {
        return toLinkPath(path).getFileSystem().store();
    }
    
    @Override
    public void checkAccess(final Path path, final AccessMode... modes) throws IOException {
        if (modes.length == 0 && !toLinkPath(path).exists()) {
            throw new NoSuchFileException(path.toString());
        }
        final AccessMode[] var3 = modes;
        for (int var4 = modes.length, var5 = 0; var5 < var4; ++var5) {
            final AccessMode accessMode = var3[var5];
            switch (accessMode) {
                case READ: {
                    if (!toLinkPath(path).exists()) {
                        throw new NoSuchFileException(path.toString());
                    }
                    break;
                }
                case EXECUTE:
                case WRITE: {
                    throw new AccessDeniedException(accessMode.toString());
                }
            }
        }
    }
    
    @Override
    public <V extends FileAttributeView> V getFileAttributeView(final Path path, final Class<V> type, final LinkOption... options) {
        final LinkFSPath linkFsPath = toLinkPath(path);
        return (V)((type == BasicFileAttributeView.class) ? linkFsPath.getBasicAttributeView() : null);
    }
    
    @Override
    public <A extends BasicFileAttributes> A readAttributes(final Path path, final Class<A> type, final LinkOption... options) throws IOException {
        final LinkFSPath linkFsPath = toLinkPath(path).toAbsolutePath();
        if (type == BasicFileAttributes.class) {
            return (A)linkFsPath.getBasicAttributes();
        }
        throw new UnsupportedOperationException("Attributes of type " + type.getName() + " not supported");
    }
    
    @Override
    public Map<String, Object> readAttributes(final Path path, final String attributes, final LinkOption... options) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void setAttribute(final Path path, final String attribute, final Object value, final LinkOption... options) {
        throw new ReadOnlyFileSystemException();
    }
    
    private static LinkFSPath toLinkPath(final Path path) {
        if (path == null) {
            throw new NullPointerException();
        }
        if (path instanceof final LinkFSPath linkFsPath) {
            return linkFsPath;
        }
        throw new ProviderMismatchException();
    }
}
