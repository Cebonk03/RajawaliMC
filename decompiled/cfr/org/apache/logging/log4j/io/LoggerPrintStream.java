/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.Locale;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.io.internal.InternalPrintStream;
import org.apache.logging.log4j.spi.ExtendedLogger;

public class LoggerPrintStream
extends PrintStream {
    private static final String FQCN = LoggerPrintStream.class.getName();
    private final InternalPrintStream psLogger;
    private static transient /* synthetic */ String pEUGmpQnRf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected LoggerPrintStream(ExtendedLogger logger, boolean autoFlush, Charset charset, String fqcn, Level level, Marker marker) throws UnsupportedEncodingException {
        super(new PrintStream(new ByteArrayOutputStream()));
        this.psLogger = new InternalPrintStream(logger, autoFlush, charset, fqcn == null ? FQCN : fqcn, level, marker);
    }

    protected LoggerPrintStream(OutputStream out, boolean autoFlush, Charset charset, ExtendedLogger logger, String fqcn, Level level, Marker marker) throws UnsupportedEncodingException {
        super(new PrintStream(out));
        this.psLogger = new InternalPrintStream(out, autoFlush, charset, logger, fqcn == null ? FQCN : fqcn, level, marker);
    }

    private static Charset ensureNonNull(Charset charset) {
        return charset == null ? Charset.defaultCharset() : charset;
    }

    @Override
    public LoggerPrintStream append(char c) {
        this.psLogger.append(c);
        return this;
    }

    @Override
    public LoggerPrintStream append(CharSequence csq) {
        this.psLogger.append(csq);
        return this;
    }

    @Override
    public LoggerPrintStream append(CharSequence csq, int start, int end) {
        this.psLogger.append(csq, start, end);
        return this;
    }

    @Override
    public boolean checkError() {
        return this.psLogger.checkError();
    }

    @Override
    public void close() {
        this.psLogger.close();
    }

    @Override
    public void flush() {
        this.psLogger.flush();
    }

    @Override
    public LoggerPrintStream format(Locale l, String format, Object ... args) {
        this.psLogger.format(l, format, args);
        return this;
    }

    @Override
    public LoggerPrintStream format(String format, Object ... args) {
        this.psLogger.format(format, args);
        return this;
    }

    @Override
    public void print(boolean b) {
        this.psLogger.print(b);
    }

    @Override
    public void print(char c) {
        this.psLogger.print(c);
    }

    @Override
    public void print(char[] s) {
        this.psLogger.print(s);
    }

    @Override
    public void print(double d) {
        this.psLogger.print(d);
    }

    @Override
    public void print(float f) {
        this.psLogger.print(f);
    }

    @Override
    public void print(int i) {
        this.psLogger.print(i);
    }

    @Override
    public void print(long l) {
        this.psLogger.print(l);
    }

    @Override
    public void print(Object obj) {
        this.psLogger.print(obj);
    }

    @Override
    public void print(String s) {
        this.psLogger.print(s);
    }

    @Override
    public LoggerPrintStream printf(Locale l, String format, Object ... args) {
        this.psLogger.printf(l, format, args);
        return this;
    }

    @Override
    public LoggerPrintStream printf(String format, Object ... args) {
        this.psLogger.printf(format, args);
        return this;
    }

    @Override
    public void println() {
        this.psLogger.println();
    }

    @Override
    public void println(boolean x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(char x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(char[] x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(double x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(float x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(int x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(long x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(Object x) {
        this.psLogger.println(x);
    }

    @Override
    public void println(String x) {
        this.psLogger.println(x);
    }

    public String toString() {
        return LoggerPrintStream.class.getSimpleName() + this.psLogger.toString();
    }

    @Override
    public void write(byte[] b) throws IOException {
        this.psLogger.write(b);
    }

    @Override
    public void write(byte[] b, int off, int len) {
        this.psLogger.write(b, off, len);
    }

    @Override
    public void write(int b) {
        this.psLogger.write(b);
    }
}

