// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics.profiling;

import org.apache.commons.lang3.tuple.Pair;
import net.minecraft.util.profiling.ActiveProfiler;
import net.minecraft.util.TimeUtil;
import java.util.Iterator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;
import net.minecraft.util.profiling.ProfileCollector;
import java.util.function.Supplier;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Set;

public class ProfilerSamplerAdapter
{
    private final Set<String> previouslyFoundSamplerNames;
    
    public ProfilerSamplerAdapter() {
        this.previouslyFoundSamplerNames = new ObjectOpenHashSet<String>();
    }
    
    public Set<MetricSampler> newSamplersFoundInProfiler(final Supplier<ProfileCollector> profiles) {
        final Set<MetricSampler> set = profiles.get().getChartedPaths().stream().filter(pair -> !this.previouslyFoundSamplerNames.contains(pair.getLeft())).map(pair -> samplerForProfilingPath(profiles, pair.getLeft(), pair.getRight())).collect((Collector<? super Object, ?, Set<MetricSampler>>)Collectors.toSet());
        for (final MetricSampler metricSampler : set) {
            this.previouslyFoundSamplerNames.add(metricSampler.getName());
        }
        return set;
    }
    
    private static MetricSampler samplerForProfilingPath(final Supplier<ProfileCollector> profiles, final String name, final MetricCategory category) {
        return MetricSampler.create(name, category, () -> {
            final ActiveProfiler.PathEntry entry = profiles.get().getEntry(name);
            return (entry == null) ? 0.0 : (entry.getMaxDuration() / (double)TimeUtil.NANOSECONDS_PER_MILLISECOND);
        });
    }
}
