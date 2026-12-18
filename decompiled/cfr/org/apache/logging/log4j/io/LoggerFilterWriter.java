/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.io;

import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.io.internal.InternalFilterWriter;
import org.apache.logging.log4j.spi.ExtendedLogger;

public class LoggerFilterWriter
extends FilterWriter {
    private static final String FQCN = LoggerFilterWriter.class.getName();
    private final InternalFilterWriter logger;
    private static transient /* synthetic */ String qqFRaHvsfS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected LoggerFilterWriter(Writer out, ExtendedLogger logger, String fqcn, Level level, Marker marker) {
        super(out);
        this.logger = new InternalFilterWriter(out, logger, fqcn == null ? FQCN : fqcn, level, marker);
    }

    @Override
    public void close() throws IOException {
        this.logger.close();
    }

    @Override
    public void flush() throws IOException {
        this.logger.flush();
    }

    public String toString() {
        return LoggerFilterWriter.class.getSimpleName() + this.logger.toString();
    }

    @Override
    public void write(char[] cbuf) throws IOException {
        this.logger.write(cbuf);
    }

    @Override
    public void write(char[] cbuf, int off, int len) throws IOException {
        this.logger.write(cbuf, off, len);
    }

    @Override
    public void write(int c) throws IOException {
        this.logger.write(c);
    }

    @Override
    public void write(String str) throws IOException {
        this.logger.write(str);
    }

    @Override
    public void write(String str, int off, int len) throws IOException {
        this.logger.write(str, off, len);
    }
}

