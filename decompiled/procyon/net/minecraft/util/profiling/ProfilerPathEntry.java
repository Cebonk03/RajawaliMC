// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import it.unimi.dsi.fastutil.objects.Object2LongMap;

public interface ProfilerPathEntry
{
    long getDuration();
    
    long getMaxDuration();
    
    long getCount();
    
    Object2LongMap<String> getCounters();
}
