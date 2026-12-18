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
import org.apache.logging.log4j.io.internal.InternalBufferedReader;
import java.io.BufferedReader;

public class LoggerBufferedReader extends BufferedReader
{
    private static final String FQCN;
    private final InternalBufferedReader reader;
    
    protected LoggerBufferedReader(final Reader reader, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(reader);
        this.reader = new InternalBufferedReader(reader, logger, (fqcn == null) ? LoggerBufferedReader.FQCN : fqcn, level, marker);
    }
    
    protected LoggerBufferedReader(final Reader reader, final int size, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(reader);
        this.reader = new InternalBufferedReader(reader, size, logger, (fqcn == null) ? LoggerBufferedReader.FQCN : fqcn, level, marker);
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
    public String readLine() throws IOException {
        return this.reader.readLine();
    }
    
    static {
        FQCN = LoggerBufferedReader.class.getName();
    }
}
