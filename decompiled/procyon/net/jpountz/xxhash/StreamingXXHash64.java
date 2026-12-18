// 
// Decompiled by Procyon v0.6.0
// 

package net.jpountz.xxhash;

import java.util.zip.Checksum;
import java.io.Closeable;

public abstract class StreamingXXHash64 implements Closeable
{
    final long seed;
    
    StreamingXXHash64(final long seed) {
        this.seed = seed;
    }
    
    public abstract long getValue();
    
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
        return (Checksum)new StreamingXXHash64.StreamingXXHash64$1(this);
    }
    
    interface Factory
    {
        StreamingXXHash64 newStreamingHash(final long p0);
    }
}
