// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import java.nio.channels.OverlappingFileLockException;
import java.nio.channels.FileChannel;
import java.util.Iterator;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.RandomAccessFile;
import java.nio.file.attribute.FileAttribute;
import java.util.Map;
import java.nio.channels.FileLock;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.Properties;
import java.io.File;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;

@Singleton
@Named
public final class DefaultTrackingFileManager implements TrackingFileManager
{
    private static final Logger LOGGER;
    
    @Override
    public Properties read(final File file) {
        if (Files.isReadable(file.toPath())) {
            synchronized (this.getMutex(file)) {
                try (final FileInputStream stream = new FileInputStream(file);
                     final FileLock unused = this.fileLock(stream.getChannel(), Math.max(1L, file.length()), true)) {
                    final Properties props = new Properties();
                    props.load(stream);
                    return props;
                }
                catch (final IOException e) {
                    DefaultTrackingFileManager.LOGGER.warn("Failed to read tracking file '{}'", file, e);
                    throw new UncheckedIOException(e);
                }
            }
        }
        return null;
    }
    
    @Override
    public Properties update(final File file, final Map<String, String> updates) {
        final Properties props = new Properties();
        try {
            Files.createDirectories(file.getParentFile().toPath(), (FileAttribute<?>[])new FileAttribute[0]);
        }
        catch (final IOException e) {
            DefaultTrackingFileManager.LOGGER.warn("Failed to create tracking file parent '{}'", file, e);
            throw new UncheckedIOException(e);
        }
        synchronized (this.getMutex(file)) {
            try (final RandomAccessFile raf = new RandomAccessFile(file, "rw");
                 final FileLock unused = this.fileLock(raf.getChannel(), Math.max(1L, raf.length()), false)) {
                if (raf.length() > 0L) {
                    final byte[] buffer = new byte[(int)raf.length()];
                    raf.readFully(buffer);
                    props.load(new ByteArrayInputStream(buffer));
                }
                for (final Map.Entry<String, String> update : updates.entrySet()) {
                    if (update.getValue() == null) {
                        props.remove(update.getKey());
                    }
                    else {
                        props.setProperty(update.getKey(), update.getValue());
                    }
                }
                DefaultTrackingFileManager.LOGGER.debug("Writing tracking file '{}'", file);
                final ByteArrayOutputStream stream = new ByteArrayOutputStream(2048);
                props.store(stream, "NOTE: This is a Maven Resolver internal implementation file, its format can be changed without prior notice.");
                raf.seek(0L);
                raf.write(stream.toByteArray());
                raf.setLength(raf.getFilePointer());
            }
            catch (final IOException e2) {
                DefaultTrackingFileManager.LOGGER.warn("Failed to write tracking file '{}'", file, e2);
                throw new UncheckedIOException(e2);
            }
        }
        return props;
    }
    
    private Object getMutex(final File file) {
        try {
            return file.getCanonicalPath().intern();
        }
        catch (final IOException e) {
            DefaultTrackingFileManager.LOGGER.warn("Failed to canonicalize path {}", file, e);
            return file.getAbsolutePath().intern();
        }
    }
    
    private FileLock fileLock(final FileChannel channel, final long size, final boolean shared) throws IOException {
        FileLock lock = null;
        int attempts = 8;
        while (attempts >= 0) {
            try {
                lock = channel.lock(0L, size, shared);
            }
            catch (final OverlappingFileLockException e) {
                if (attempts <= 0) {
                    throw new IOException(e);
                }
                try {
                    Thread.sleep(50L);
                }
                catch (final InterruptedException e2) {
                    Thread.currentThread().interrupt();
                }
                --attempts;
                continue;
            }
            break;
        }
        if (lock == null) {
            throw new IOException("Could not lock file");
        }
        return lock;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultTrackingFileManager.class);
    }
}
