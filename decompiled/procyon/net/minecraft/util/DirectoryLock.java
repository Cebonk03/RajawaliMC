// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.nio.charset.StandardCharsets;
import java.nio.file.NoSuchFileException;
import java.nio.file.AccessDeniedException;
import java.io.IOException;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.ByteBuffer;
import java.nio.channels.FileLock;
import java.nio.channels.FileChannel;

public class DirectoryLock implements AutoCloseable
{
    public static final String LOCK_FILE = "session.lock";
    private final FileChannel lockFile;
    private final FileLock lock;
    private static final ByteBuffer DUMMY;
    
    public static DirectoryLock create(final Path path) throws IOException {
        final Path path2 = path.resolve("session.lock");
        FileUtil.createDirectoriesSafe(path);
        final FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            fileChannel.write(DirectoryLock.DUMMY.duplicate());
            fileChannel.force(true);
            final FileLock fileLock = fileChannel.tryLock();
            if (fileLock == null) {
                throw LockException.alreadyLocked(path2);
            }
            return new DirectoryLock(fileChannel, fileLock);
        }
        catch (final IOException var6) {
            try {
                fileChannel.close();
            }
            catch (final IOException var7) {
                var6.addSuppressed(var7);
            }
            throw var6;
        }
    }
    
    private DirectoryLock(final FileChannel lockFile, final FileLock lock) {
        this.lockFile = lockFile;
        this.lock = lock;
    }
    
    @Override
    public void close() throws IOException {
        try {
            if (this.lock.isValid()) {
                this.lock.release();
            }
        }
        finally {
            if (this.lockFile.isOpen()) {
                this.lockFile.close();
            }
        }
    }
    
    public boolean isValid() {
        return this.lock.isValid();
    }
    
    public static boolean isLocked(final Path path) throws IOException {
        final Path path2 = path.resolve("session.lock");
        try {
            boolean var4;
            try (final FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.WRITE);
                 final FileLock fileLock = fileChannel.tryLock()) {
                var4 = (fileLock == null);
            }
            return var4;
        }
        catch (final AccessDeniedException var5) {
            return true;
        }
        catch (final NoSuchFileException var6) {
            return false;
        }
    }
    
    static {
        final byte[] bytes = "\u2603".getBytes(StandardCharsets.UTF_8);
        (DUMMY = ByteBuffer.allocateDirect(bytes.length)).put(bytes);
        DirectoryLock.DUMMY.flip();
    }
    
    public static class LockException extends IOException
    {
        private LockException(final Path path, final String message) {
            super(String.valueOf(path.toAbsolutePath()) + ": " + message);
        }
        
        public static LockException alreadyLocked(final Path path) {
            return new LockException(path, "already locked (possibly by other Minecraft instance?)");
        }
    }
    
    public static class DummyDirectoryLock extends DirectoryLock
    {
        public static final DummyDirectoryLock INSTANCE;
        
        private DummyDirectoryLock() {
            super(null, null);
        }
        
        public static DirectoryLock create(final Path path) {
            return DummyDirectoryLock.INSTANCE;
        }
        
        @Override
        public void close() {
        }
        
        @Override
        public boolean isValid() {
            return true;
        }
        
        static {
            INSTANCE = new DummyDirectoryLock();
        }
    }
}
