// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io;

import java.io.IOException;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.ExtendedLogger;
import java.nio.charset.Charset;
import java.io.InputStream;
import org.apache.logging.log4j.io.internal.InternalBufferedInputStream;
import java.io.BufferedInputStream;

public class LoggerBufferedInputStream extends BufferedInputStream
{
    private static final String FQCN;
    private InternalBufferedInputStream stream;
    
    protected LoggerBufferedInputStream(final InputStream in, final Charset charset, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(in);
        this.stream = new InternalBufferedInputStream(in, charset, logger, (fqcn == null) ? LoggerBufferedInputStream.FQCN : fqcn, level, marker);
    }
    
    protected LoggerBufferedInputStream(final InputStream in, final Charset charset, final int size, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(in);
        this.stream = new InternalBufferedInputStream(in, charset, size, logger, (fqcn == null) ? LoggerBufferedInputStream.FQCN : fqcn, level, marker);
    }
    
    @Override
    public void close() throws IOException {
        this.stream.close();
    }
    
    @Override
    public synchronized int read() throws IOException {
        return this.stream.read();
    }
    
    @Override
    public int read(final byte[] b) throws IOException {
        return this.stream.read(b);
    }
    
    @Override
    public synchronized int read(final byte[] b, final int off, final int len) throws IOException {
        return this.stream.read(b, off, len);
    }
    
    @Override
    public String toString() {
        return LoggerBufferedInputStream.class.getSimpleName() + this.stream.toString();
    }
    
    static {
        FQCN = LoggerBufferedInputStream.class.getName();
    }
}
