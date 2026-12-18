// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io.internal;

import java.io.IOException;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.ExtendedLogger;
import java.nio.charset.Charset;
import java.io.OutputStream;
import org.apache.logging.log4j.io.ByteStreamLogger;
import java.io.FilterOutputStream;

public class InternalFilterOutputStream extends FilterOutputStream
{
    private final ByteStreamLogger logger;
    private final String fqcn;
    
    public InternalFilterOutputStream(final OutputStream out, final Charset charset, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(out);
        this.logger = new ByteStreamLogger(logger, level, marker, charset);
        this.fqcn = fqcn;
    }
    
    @Override
    public void close() throws IOException {
        this.out.close();
        this.logger.close(this.fqcn);
    }
    
    @Override
    public void flush() throws IOException {
        this.out.flush();
    }
    
    @Override
    public String toString() {
        return "{stream=" + this.out + '}';
    }
    
    @Override
    public void write(final byte[] b) throws IOException {
        this.out.write(b);
        this.logger.put(this.fqcn, b, 0, b.length);
    }
    
    @Override
    public void write(final byte[] b, final int off, final int len) throws IOException {
        this.out.write(b, off, len);
        this.logger.put(this.fqcn, b, off, len);
    }
    
    @Override
    public void write(final int b) throws IOException {
        this.out.write(b);
        this.logger.put(this.fqcn, (byte)(b & 0xFF));
    }
}
