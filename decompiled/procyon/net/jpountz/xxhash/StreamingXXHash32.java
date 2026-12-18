// 
// Decompiled by Procyon v0.6.0
// 

package net.jpountz.xxhash;

import java.util.zip.Checksum;
import java.io.Closeable;

public abstract class StreamingXXHash32 implements Closeable
{
    final int seed;
    
    StreamingXXHash32(final int seed) {
        this.seed = seed;
    }
    
    public abstract int getValue();
    
    public abstract void update(final byte[] p0, final int p1, final int p2);
    
    public abstract void reset();
    
    @Override
    public void close() {
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "(seed=" + this.seed + ")";
    }
    
    public final Checksum asChecksum() {
        return (Checksum)new StreamingXXHash32.StreamingXXHash32$1(this);
    }
    
    interface Factory
    {
        StreamingXXHash32 newStreamingHash(final int p0);
    }
}
