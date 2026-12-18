// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.named.providers;

import java.nio.file.Path;
import org.eclipse.aether.named.support.FileLockNamedLock;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Predicate;
import org.eclipse.aether.named.support.Retry;
import java.nio.file.AccessDeniedException;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Paths;
import org.eclipse.aether.named.support.NamedLockSupport;
import java.util.concurrent.ConcurrentHashMap;
import java.nio.channels.FileChannel;
import java.util.concurrent.ConcurrentMap;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.named.support.NamedLockFactorySupport;

@Singleton
@Named("file-lock")
public class FileLockNamedLockFactory extends NamedLockFactorySupport
{
    public static final String NAME = "file-lock";
    private static final boolean DELETE_LOCK_FILES;
    private static final int ATTEMPTS;
    private static final long SLEEP_MILLIS;
    private final ConcurrentMap<String, FileChannel> fileChannels;
    
    public FileLockNamedLockFactory() {
        this.fileChannels = new ConcurrentHashMap<String, FileChannel>();
    }
    
    @Override
    protected NamedLockSupport createLock(final String name) {
        final Path path = Paths.get(name, new String[0]);
        final FileChannel fileChannel = this.fileChannels.computeIfAbsent(name, k -> {
            try {
                Files.createDirectories(path.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
                final FileChannel channel = (FileChannel)Retry.retry(FileLockNamedLockFactory.ATTEMPTS, FileLockNamedLockFactory.SLEEP_MILLIS, () -> {
                    try {
                        if (FileLockNamedLockFactory.DELETE_LOCK_FILES) {
                            return FileChannel.open(path, StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.DELETE_ON_CLOSE);
                        }
                        else {
                            return FileChannel.open(path, StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE);
                        }
                    }
                    catch (final AccessDeniedException e3) {
                        return null;
                    }
                }, (Predicate)null, (Object)null);
                if (channel == null) {
                    new IllegalStateException("Could not open file channel for '" + name + "' after " + FileLockNamedLockFactory.ATTEMPTS + " attempts; giving up");
                    throw;
                }
                else {
                    return channel;
                }
            }
            catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
                new RuntimeException("Interrupted while opening file channel for '" + name + "'", e);
                throw;
            }
            catch (final IOException e2) {
                new UncheckedIOException("Failed to open file channel for '" + name + "'", e2);
                throw;
            }
        });
        return new FileLockNamedLock(name, fileChannel, this);
    }
    
    @Override
    protected void destroyLock(final String name) {
        final FileChannel fileChannel = this.fileChannels.remove(name);
        if (fileChannel == null) {
            throw new IllegalStateException("File channel expected, but does not exist: " + name);
        }
        try {
            fileChannel.close();
        }
        catch (final IOException e) {
            throw new UncheckedIOException("Failed to close file channel for '" + name + "'", e);
        }
    }
    
    static {
        DELETE_LOCK_FILES = Boolean.parseBoolean(System.getProperty("aether.named.file-lock.deleteLockFiles", Boolean.TRUE.toString()));
        ATTEMPTS = Integer.parseInt(System.getProperty("aether.named.file-lock.attempts", "5"));
        SLEEP_MILLIS = Long.parseLong(System.getProperty("aether.named.file-lock.sleepMillis", "50"));
    }
}
