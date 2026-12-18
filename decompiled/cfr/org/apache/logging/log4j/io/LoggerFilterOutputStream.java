/*
 * Decompiled with CFR 0.152.
 */
package org.apache.logging.log4j.io;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.io.internal.InternalFilterOutputStream;
import org.apache.logging.log4j.spi.ExtendedLogger;

public class LoggerFilterOutputStream
extends FilterOutputStream {
    private static final String FQCN = LoggerFilterOutputStream.class.getName();
    private final InternalFilterOutputStream logger;
    private static transient /* synthetic */ String mRFGLgTybb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected LoggerFilterOutputStream(OutputStream out, Charset charset, ExtendedLogger logger, String fqcn, Level level, Marker marker) {
        super(out);
        this.logger = new InternalFilterOutputStream(out, charset, logger, fqcn == null ? FQCN : fqcn, level, marker);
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
        return LoggerFilterOutputStream.class.getSimpleName() + this.logger.toString();
    }

    @Override
    public void write(byte[] b) throws IOException {
        this.logger.write(b);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        this.logger.write(b, off, len);
    }

    @Override
    public void write(int b) throws IOException {
        this.logger.write(b);
    }
}

