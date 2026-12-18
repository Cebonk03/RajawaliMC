// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.io.output;

import java.io.IOException;
import java.io.OutputStream;

public class NullOutputStream extends OutputStream
{
    public static final NullOutputStream INSTANCE;
    @Deprecated
    public static final NullOutputStream NULL_OUTPUT_STREAM;
    
    @Deprecated
    public NullOutputStream() {
    }
    
    @Override
    public void write(final byte[] b) throws IOException {
    }
    
    @Override
    public void write(final byte[] b, final int off, final int len) {
    }
    
    @Override
    public void write(final int b) {
    }
    
    static {
        INSTANCE = new NullOutputStream();
        NULL_OUTPUT_STREAM = NullOutputStream.INSTANCE;
    }
}
