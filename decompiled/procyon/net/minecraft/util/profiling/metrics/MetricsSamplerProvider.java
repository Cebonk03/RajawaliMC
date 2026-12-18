// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics;

import java.util.Set;
import net.minecraft.util.profiling.ProfileCollector;
import java.util.function.Supplier;

public interface MetricsSamplerProvider
{
    Set<MetricSampler> samplers(final Supplier<ProfileCollector> p0);
}
