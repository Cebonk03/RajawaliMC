// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io.internal;

import java.io.IOException;
import java.nio.charset.Charset;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.ExtendedLogger;
import org.apache.logging.log4j.io.ByteStreamLogger;
import java.io.OutputStream;

public class InternalOutputStream extends OutputStream
{
    private final ByteStreamLogger logger;
    private final String fqcn;
    
    public InternalOutputStream(final ExtendedLogger logger, final Level level, final Marker marker, final Charset charset, final String fqcn) {
        this.logger = new ByteStreamLogger(logger, level, marker, charset);
        this.fqcn = fqcn;
    }
    
    @Override
    public void close() throws IOException {
        this.logger.close(this.fqcn);
    }
    
    @Override
    public void flush() throws IOException {
    }
    
    @Override
    public void write(final byte[] b) throws IOException {
        this.logger.put(this.fqcn, b, 0, b.length);
    }
    
    @Override
    public void write(final byte[] b, final int off, final int len) throws IOException {
        this.logger.put(this.fqcn, b, off, len);
    }
    
    @Override
    public void write(final int b) throws IOException {
        this.logger.put(this.fqcn, (byte)(b & 0xFF));
    }
}
