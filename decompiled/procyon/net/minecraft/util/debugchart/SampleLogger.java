// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debugchart;

public interface SampleLogger
{
    void logFullSample(final long[] p0);
    
    void logSample(final long p0);
    
    void logPartialSample(final long p0, final int p1);
}
