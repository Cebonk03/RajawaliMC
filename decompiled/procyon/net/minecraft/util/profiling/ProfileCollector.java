// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import net.minecraft.util.profiling.metrics.MetricCategory;
import org.apache.commons.lang3.tuple.Pair;
import java.util.Set;

public interface ProfileCollector extends ProfilerFiller
{
    ProfileResults getResults();
    
    ActiveProfiler.PathEntry getEntry(final String p0);
    
    Set<Pair<String, MetricCategory>> getChartedPaths();
}
