// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debugchart;

public interface SampleStorage
{
    int capacity();
    
    int size();
    
    long get(final int p0);
    
    long get(final int p0, final int p1);
    
    void reset();
}
