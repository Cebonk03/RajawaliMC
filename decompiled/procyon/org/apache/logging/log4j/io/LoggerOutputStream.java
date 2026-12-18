// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io;

import java.io.IOException;
import java.nio.charset.Charset;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.ExtendedLogger;
import org.apache.logging.log4j.io.internal.InternalOutputStream;
import java.io.OutputStream;

public class LoggerOutputStream extends OutputStream
{
    private static final String FQCN;
    private final InternalOutputStream logger;
    
    protected LoggerOutputStream(final ExtendedLogger logger, final Level level, final Marker marker, final Charset charset, final String fqcn) {
        this.logger = new InternalOutputStream(logger, level, marker, charset, (fqcn == null) ? LoggerOutputStream.FQCN : fqcn);
    }
    
    @Override
    public void close() throws IOException {
        this.logger.close();
    }
    
    @Override
    public void flush() throws IOException {
    }
    
    @Override
    public void write(final byte[] b) throws IOException {
        this.logger.write(b);
    }
    
    @Override
    public void write(final byte[] b, final int off, final int len) throws IOException {
        this.logger.write(b, off, len);
    }
    
    @Override
    public void write(final int b) throws IOException {
        this.logger.write(b);
    }
    
    static {
        FQCN = LoggerOutputStream.class.getName();
    }
}
