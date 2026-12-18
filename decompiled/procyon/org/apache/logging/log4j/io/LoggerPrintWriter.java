// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io;

import java.io.IOException;
import java.util.Locale;
import java.io.Writer;
import java.io.StringWriter;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.spi.ExtendedLogger;
import org.apache.logging.log4j.io.internal.InternalPrintWriter;
import java.io.PrintWriter;

public class LoggerPrintWriter extends PrintWriter
{
    private static final String FQCN;
    private final InternalPrintWriter writer;
    
    protected LoggerPrintWriter(final ExtendedLogger logger, final boolean autoFlush, final String fqcn, final Level level, final Marker marker) {
        super(new StringWriter());
        this.writer = new InternalPrintWriter(logger, autoFlush, (fqcn == null) ? LoggerPrintWriter.FQCN : fqcn, level, marker);
    }
    
    protected LoggerPrintWriter(final Writer writer, final boolean autoFlush, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) {
        super(writer);
        this.writer = new InternalPrintWriter(writer, autoFlush, logger, (fqcn == null) ? LoggerPrintWriter.FQCN : fqcn, level, marker);
    }
    
    @Override
    public LoggerPrintWriter append(final char c) {
        this.writer.append(c);
        return this;
    }
    
    @Override
    public LoggerPrintWriter append(final CharSequence csq) {
        this.writer.append(csq);
        return this;
    }
    
    @Override
    public LoggerPrintWriter append(final CharSequence csq, final int start, final int end) {
        this.writer.append(csq, start, end);
        return this;
    }
    
    @Override
    public boolean checkError() {
        return this.writer.checkError();
    }
    
    @Override
    public void close() {
        this.writer.close();
    }
    
    @Override
    public void flush() {
        this.writer.flush();
    }
    
    @Override
    public LoggerPrintWriter format(final Locale l, final String format, final Object... args) {
        this.writer.format(l, format, args);
        return this;
    }
    
    @Override
    public LoggerPrintWriter format(final String format, final Object... args) {
        this.writer.format(format, args);
        return this;
    }
    
    @Override
    public void print(final boolean b) {
        this.writer.print(b);
    }
    
    @Override
    public void print(final char c) {
        this.writer.print(c);
    }
    
    @Override
    public void print(final char[] s) {
        this.writer.print(s);
    }
    
    @Override
    public void print(final double d) {
        this.writer.print(d);
    }
    
    @Override
    public void print(final float f) {
        this.writer.print(f);
    }
    
    @Override
    public void print(final int i) {
        this.writer.print(i);
    }
    
    @Override
    public void print(final long l) {
        this.writer.print(l);
    }
    
    @Override
    public void print(final Object obj) {
        this.writer.print(obj);
    }
    
    @Override
    public void print(final String s) {
        this.writer.print(s);
    }
    
    @Override
    public LoggerPrintWriter printf(final Locale l, final String format, final Object... args) {
        this.writer.printf(l, format, args);
        return this;
    }
    
    @Override
    public LoggerPrintWriter printf(final String format, final Object... args) {
        this.writer.printf(format, args);
        return this;
    }
    
    @Override
    public void println() {
        this.writer.println();
    }
    
    @Override
    public void println(final boolean x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final char x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final char[] x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final double x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final float x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final int x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final long x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final Object x) {
        this.writer.println(x);
    }
    
    @Override
    public void println(final String x) {
        this.writer.println(x);
    }
    
    @Override
    public String toString() {
        return LoggerPrintWriter.class.getSimpleName() + this.writer.toString();
    }
    
    @Override
    public void write(final char[] buf) {
        this.writer.write(buf);
    }
    
    @Override
    public void write(final char[] buf, final int off, final int len) {
        this.writer.write(buf, off, len);
    }
    
    @Override
    public void write(final int c) {
        this.writer.write(c);
    }
    
    @Override
    public void write(final String s) {
        this.writer.write(s);
    }
    
    @Override
    public void write(final String s, final int off, final int len) {
        this.writer.write(s, off, len);
    }
    
    static {
        FQCN = LoggerPrintWriter.class.getName();
    }
}
