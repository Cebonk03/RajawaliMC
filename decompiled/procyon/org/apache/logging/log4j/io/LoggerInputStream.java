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
import org.apache.logging.log4j.io.internal.InternalInputStream;
import java.io.FilterInputStream;

public class LoggerInputStream extends FilterInputStream
{
    private static final String FQCN;
    private final InternalInputStream logger;
    
    protected LoggerInputStream(final InputStream in, final Charset charset, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(in);
        this.logger = new InternalInputStream(in, charset, logger, (fqcn == null) ? LoggerInputStream.FQCN : fqcn, level, marker);
    }
    
    @Override
    public void close() throws IOException {
        this.logger.close();
    }
    
    @Override
    public int read() throws IOException {
        return this.logger.read();
    }
    
    @Override
    public int read(final byte[] b) throws IOException {
        return this.logger.read(b);
    }
    
    @Override
    public int read(final byte[] b, final int off, final int len) throws IOException {
        return this.logger.read(b, off, len);
    }
    
    @Override
    public String toString() {
        return LoggerInputStream.class.getSimpleName() + this.logger.toString();
    }
    
    static {
        FQCN = LoggerInputStream.class.getName();
    }
}
