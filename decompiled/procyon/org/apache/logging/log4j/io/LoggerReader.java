// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io;

import java.nio.CharBuffer;
import java.io.IOException;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.ExtendedLogger;
import java.io.Reader;
import org.apache.logging.log4j.io.internal.InternalReader;
import java.io.FilterReader;

public class LoggerReader extends FilterReader
{
    private static final String FQCN;
    private final InternalReader reader;
    
    protected LoggerReader(final Reader reader, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(reader);
        this.reader = new InternalReader(reader, logger, (fqcn == null) ? LoggerReader.FQCN : fqcn, level, marker);
    }
    
    @Override
    public void close() throws IOException {
        this.reader.close();
    }
    
    @Override
    public int read() throws IOException {
        return this.reader.read();
    }
    
    @Override
    public int read(final char[] cbuf) throws IOException {
        return this.reader.read(cbuf);
    }
    
    @Override
    public int read(final char[] cbuf, final int off, final int len) throws IOException {
        return this.reader.read(cbuf, off, len);
    }
    
    @Override
    public int read(final CharBuffer target) throws IOException {
        return this.reader.read(target);
    }
    
    @Override
    public String toString() {
        return LoggerReader.class.getSimpleName() + this.reader.toString();
    }
    
    static {
        FQCN = LoggerReader.class.getName();
    }
}
