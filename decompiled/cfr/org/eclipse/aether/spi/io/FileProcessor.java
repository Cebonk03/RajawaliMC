/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.spi.io;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

public interface FileProcessor {
    public boolean mkdirs(File var1);

    public void write(File var1, String var2) throws IOException;

    public void write(File var1, InputStream var2) throws IOException;

    public void move(File var1, File var2) throws IOException;

    public void copy(File var1, File var2) throws IOException;

    public long copy(File var1, File var2, ProgressListener var3) throws IOException;

    public String readChecksum(File var1) throws IOException;

    public void writeChecksum(File var1, String var2) throws IOException;

    public static interface ProgressListener {
        public void progressed(ByteBuffer var1) throws IOException;
    }
}

