// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io;

import java.io.IOException;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.ExtendedLogger;
import java.io.Writer;
import org.apache.logging.log4j.io.internal.InternalFilterWriter;
import java.io.FilterWriter;

public class LoggerFilterWriter extends FilterWriter
{
    private static final String FQCN;
    private final InternalFilterWriter logger;
    
    protected LoggerFilterWriter(final Writer out, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(out);
        this.logger = new InternalFilterWriter(out, logger, (fqcn == null) ? LoggerFilterWriter.FQCN : fqcn, level, marker);
    }
    
    @Override
    public void close() throws IOException {
        this.logger.close();
    }
    
    @Override
    public void flush() throws IOException {
        this.logger.flush();
    }
    
    @Override
    public String toString() {
        return LoggerFilterWriter.class.getSimpleName() + this.logger.toString();
    }
    
    @Override
    public void write(final char[] cbuf) throws IOException {
        this.logger.write(cbuf);
    }
    
    @Override
    public void write(final char[] cbuf, final int off, final int len) throws IOException {
        this.logger.write(cbuf, off, len);
    }
    
    @Override
    public void write(final int c) throws IOException {
        this.logger.write(c);
    }
    
    @Override
    public void write(final String str) throws IOException {
        this.logger.write(str);
    }
    
    @Override
    public void write(final String str, final int off, final int len) throws IOException {
        this.logger.write(str, off, len);
    }
    
    static {
        FQCN = LoggerFilterWriter.class.getName();
    }
}
