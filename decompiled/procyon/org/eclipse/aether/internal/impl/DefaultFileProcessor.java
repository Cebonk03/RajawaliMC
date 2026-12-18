// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import java.nio.charset.StandardCharsets;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import java.nio.file.Path;
import org.eclipse.aether.util.ChecksumUtils;
import java.nio.ByteBuffer;
import java.io.OutputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedInputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.io.InputStream;
import org.eclipse.aether.util.FileUtils;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.File;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.io.FileProcessor;

@Singleton
@Named
public class DefaultFileProcessor implements FileProcessor
{
    @Override
    public boolean mkdirs(final File directory) {
        if (directory == null) {
            return false;
        }
        if (directory.exists()) {
            return false;
        }
        if (directory.mkdir()) {
            return true;
        }
        File canonDir;
        try {
            canonDir = directory.getCanonicalFile();
        }
        catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
        final File parentDir = canonDir.getParentFile();
        return parentDir != null && (this.mkdirs(parentDir) || parentDir.exists()) && canonDir.mkdir();
    }
    
    @Override
    public void write(final File target, final String data) throws IOException {
        FileUtils.writeFile(target.toPath(), p -> Files.write(p, data.getBytes(StandardCharsets.UTF_8), new OpenOption[0]));
    }
    
    @Override
    public void write(final File target, final InputStream source) throws IOException {
        FileUtils.writeFile(target.toPath(), p -> Files.copy(source, p, StandardCopyOption.REPLACE_EXISTING));
    }
    
    @Override
    public void copy(final File source, final File target) throws IOException {
        this.copy(source, target, null);
    }
    
    @Override
    public long copy(final File source, final File target, final FileProcessor.ProgressListener listener) throws IOException {
        final InputStream in = new BufferedInputStream(Files.newInputStream(source.toPath(), new OpenOption[0]));
        try (final FileUtils.CollocatedTempFile tempTarget = FileUtils.newTempFile(target.toPath())) {
            try (final OutputStream out = new BufferedOutputStream(Files.newOutputStream(tempTarget.getPath(), new OpenOption[0]))) {
                final long result = this.copy(out, in, listener);
                tempTarget.move();
                return result;
            }
            in.close();
        }
        catch (final Throwable t3) {
            try {
                in.close();
            }
            catch (final Throwable exception3) {
                t3.addSuppressed(exception3);
            }
            throw t3;
        }
    }
    
    private long copy(final OutputStream os, final InputStream is, final FileProcessor.ProgressListener listener) throws IOException {
        long total = 0L;
        final byte[] buffer = new byte[32768];
        while (true) {
            final int bytes = is.read(buffer);
            if (bytes < 0) {
                break;
            }
            os.write(buffer, 0, bytes);
            total += bytes;
            if (listener == null || bytes <= 0) {
                continue;
            }
            try {
                listener.progressed(ByteBuffer.wrap(buffer, 0, bytes));
            }
            catch (final Exception ex) {}
        }
        return total;
    }
    
    @Override
    public void move(final File source, final File target) throws IOException {
        if (!source.renameTo(target)) {
            this.copy(source, target);
            target.setLastModified(source.lastModified());
            source.delete();
        }
    }
    
    @Override
    public String readChecksum(final File checksumFile) throws IOException {
        return ChecksumUtils.read(checksumFile);
    }
    
    @Override
    public void writeChecksum(final File checksumFile, final String checksum) throws IOException {
        this.write(checksumFile, checksum);
    }
}
