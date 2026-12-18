// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.spi.io;

import java.io.InputStream;
import java.io.IOException;
import java.io.File;

public interface FileProcessor
{
    boolean mkdirs(final File p0);
    
    void write(final File p0, final String p1) throws IOException;
    
    void write(final File p0, final InputStream p1) throws IOException;
    
    void move(final File p0, final File p1) throws IOException;
    
    void copy(final File p0, final File p1) throws IOException;
    
    long copy(final File p0, final File p1, final FileProcessor.ProgressListener p2) throws IOException;
    
    String readChecksum(final File p0) throws IOException;
    
    void writeChecksum(final File p0, final String p1) throws IOException;
}
