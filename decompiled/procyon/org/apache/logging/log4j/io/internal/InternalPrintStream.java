// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.io.internal;

import java.io.IOException;
import java.util.Locale;
import java.io.UnsupportedEncodingException;
import java.io.OutputStream;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.Level;
import java.nio.charset.Charset;
import org.apache.logging.log4j.spi.ExtendedLogger;
import java.io.PrintStream;

public class InternalPrintStream extends PrintStream
{
    public InternalPrintStream(final ExtendedLogger logger, final boolean autoFlush, final Charset charset, final String fqcn, final Level level, final Marker marker) throws UnsupportedEncodingException {
        super(new InternalOutputStream(logger, level, marker, ensureNonNull(charset), fqcn), autoFlush, ensureNonNull(charset).name());
    }
    
    public InternalPrintStream(final OutputStream out, final boolean autoFlush, final Charset charset, final ExtendedLogger logger, final String fqcn, final Level level, final Marker marker) throws UnsupportedEncodingException {
        super(new InternalFilterOutputStream(out, ensureNonNull(charset), logger, fqcn, level, marker), autoFlush, ensureNonNull(charset).name());
    }
    
    private static Charset ensureNonNull(final Charset charset) {
        return (charset == null) ? Charset.defaultCharset() : charset;
    }
    
    @Override
    public InternalPrintStream append(final char c) {
        super.append(c);
        return this;
    }
    
    @Override
    public InternalPrintStream append(final CharSequence csq) {
        super.append(csq);
        return this;
    }
    
    @Override
    public InternalPrintStream append(final CharSequence csq, final int start, final int end) {
        super.append(csq, start, end);
        return this;
    }
    
    @Override
    public boolean checkError() {
        return super.checkError();
    }
    
    @Override
    public void close() {
        super.close();
    }
    
    @Override
    public void flush() {
        super.flush();
    }
    
    @Override
    public InternalPrintStream format(final Locale l, final String format, final Object... args) {
        super.format(l, format, args);
        return this;
    }
    
    @Override
    public InternalPrintStream format(final String format, final Object... args) {
        super.format(format, args);
        return this;
    }
    
    @Override
    public void print(final boolean b) {
        super.print(b);
    }
    
    @Override
    public void print(final char c) {
        super.print(c);
    }
    
    @Override
    public void print(final char[] s) {
        super.print(s);
    }
    
    @Override
    public void print(final double d) {
        super.print(d);
    }
    
    @Override
    public void print(final float f) {
        super.print(f);
    }
    
    @Override
    public void print(final int i) {
        super.print(i);
    }
    
    @Override
    public void print(final long l) {
        super.print(l);
    }
    
    @Override
    public void print(final Object obj) {
        super.print(obj);
    }
    
    @Override
    public void print(final String s) {
        super.print(s);
    }
    
    @Override
    public InternalPrintStream printf(final Locale l, final String format, final Object... args) {
        super.printf(l, format, args);
        return this;
    }
    
    @Override
    public InternalPrintStream printf(final String format, final Object... args) {
        super.printf(format, args);
        return this;
    }
    
    @Override
    public void println() {
        super.println();
    }
    
    @Override
    public void println(final boolean x) {
        super.println(x);
    }
    
    @Override
    public void println(final char x) {
        super.println(x);
    }
    
    @Override
    public void println(final char[] x) {
        super.println(x);
    }
    
    @Override
    public void println(final double x) {
        super.println(x);
    }
    
    @Override
    public void println(final float x) {
        super.println(x);
    }
    
    @Override
    public void println(final int x) {
        super.println(x);
    }
    
    @Override
    public void println(final long x) {
        super.println(x);
    }
    
    @Override
    public void println(final Object x) {
        super.println(x);
    }
    
    @Override
    public void println(final String x) {
        super.println(x);
    }
    
    @Override
    public String toString() {
        return "{stream=" + this.out + '}';
    }
    
    @Override
    public void write(final byte[] b) throws IOException {
        super.write(b);
    }
    
    @Override
    public void write(final byte[] b, final int off, final int len) {
        super.write(b, off, len);
    }
    
    @Override
    public void write(final int b) {
        super.write(b);
    }
}
