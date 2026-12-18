/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraft.util.FileUtil;

public class DirectoryLock
implements AutoCloseable {
    public static final String LOCK_FILE = "session.lock";
    private final FileChannel lockFile;
    private final FileLock lock;
    private static final ByteBuffer DUMMY;
    private static transient /* synthetic */ String gayiEblCvf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static DirectoryLock create(Path path) throws IOException {
        Path path1 = path.resolve(LOCK_FILE);
        FileUtil.createDirectoriesSafe(path);
        FileChannel fileChannel = FileChannel.open(path1, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            fileChannel.write(DUMMY.duplicate());
            fileChannel.force(true);
            FileLock fileLock = fileChannel.tryLock();
            if (fileLock == null) {
                throw LockException.alreadyLocked(path1);
            }
            return new DirectoryLock(fileChannel, fileLock);
        }
        catch (IOException var6) {
            try {
                fileChannel.close();
            }
            catch (IOException var5) {
                var6.addSuppressed(var5);
            }
            throw var6;
        }
    }

    private DirectoryLock(FileChannel lockFile, FileLock lock) {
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

    public static boolean isLocked(Path path) throws IOException {
        Path path1 = path.resolve(LOCK_FILE);
        try {
            boolean var4;
            try (FileChannel fileChannel = FileChannel.open(path1, StandardOpenOption.WRITE);
                 FileLock fileLock = fileChannel.tryLock();){
                var4 = fileLock == null;
            }
            return var4;
        }
        catch (AccessDeniedException var10) {
            return true;
        }
        catch (NoSuchFileException var11) {
            return false;
        }
    }

    static {
        byte[] bytes = "\u2603".getBytes(StandardCharsets.UTF_8);
        DUMMY = ByteBuffer.allocateDirect(bytes.length);
        DUMMY.put(bytes);
        DUMMY.flip();
    }

    public static class LockException
    extends IOException {
        private static transient /* synthetic */ String tuhDbKUKZP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private LockException(Path path, String message) {
            super(String.valueOf(path.toAbsolutePath()) + ": " + message);
        }

        public static LockException alreadyLocked(Path path) {
            return new LockException(path, "already locked (possibly by other Minecraft instance?)");
        }
    }

    public static class DummyDirectoryLock
    extends DirectoryLock {
        public static final DummyDirectoryLock INSTANCE = new DummyDirectoryLock();
        private static transient /* synthetic */ String czjJPwmxXh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private DummyDirectoryLock() {
            super(null, null);
        }

        public static DirectoryLock create(Path path) {
            return INSTANCE;
        }

        @Override
        public void close() {
        }

        @Override
        public boolean isValid() {
            return true;
        }
    }
}

