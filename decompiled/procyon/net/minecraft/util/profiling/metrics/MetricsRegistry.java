// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics;

import java.util.Objects;
import java.util.Iterator;
import java.util.stream.Stream;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.List;
import java.util.WeakHashMap;

public class MetricsRegistry
{
    public static final MetricsRegistry INSTANCE;
    private final WeakHashMap<ProfilerMeasured, Void> measuredInstances;
    
    private MetricsRegistry() {
        this.measuredInstances = new WeakHashMap<ProfilerMeasured, Void>();
    }
    
    public void add(final ProfilerMeasured key) {
        this.measuredInstances.put(key, null);
    }
    
    public List<MetricSampler> getRegisteredSamplers() {
        final Map<String, List<MetricSampler>> map = this.measuredInstances.keySet().stream().flatMap(profilerMeasured -> profilerMeasured.profiledMetrics().stream()).collect((Collector<? super Object, ?, Map<String, List<MetricSampler>>>)Collectors.groupingBy((Function<? super Object, ? extends String>)MetricSampler::getName));
        return aggregateDuplicates(map);
    }
    
    private static List<MetricSampler> aggregateDuplicates(final Map<String, List<MetricSampler>> samplers) {
        return samplers.entrySet().stream().map(entry -> {
            final String string = entry.getKey();
            final List<MetricSampler> list = entry.getValue();
            MetricSampler metricSampler = null;
            if (list.size() > 1) {
                new(net.minecraft.util.profiling.metrics.MetricsRegistry.AggregatedMetricSampler.class)();
                new AggregatedMetricSampler(string, list);
            }
            else {
                metricSampler = list.get(0);
            }
            return metricSampler;
        }).collect((Collector<? super Object, ?, List<MetricSampler>>)Collectors.toList());
    }
    
    static {
        INSTANCE = new MetricsRegistry();
    }
    
    static class AggregatedMetricSampler extends MetricSampler
    {
        private final List<MetricSampler> delegates;
        
        AggregatedMetricSampler(final String name, final List<MetricSampler> delegates) {
            super(name, delegates.get(0).getCategory(), () -> averageValueFromDelegates(delegates), () -> beforeTick(delegates), thresholdTest(delegates));
            this.delegates = delegates;
        }
        
        private static ThresholdTest thresholdTest(final List<MetricSampler> samplers) {
            return value -> samplers.stream().anyMatch(metricSampler -> metricSampler.thresholdTest != null && metricSampler.thresholdTest.test(value));
        }
        
        private static void beforeTick(final List<MetricSampler> samplers) {
            for (final MetricSampler metricSampler : samplers) {
                metricSampler.onStartTick();
            }
        }
        
        private static double averageValueFromDelegates(final List<MetricSampler> samplers) {
            double d = 0.0;
            for (final MetricSampler metricSampler : samplers) {
                d += metricSampler.getSampler().getAsDouble();
            }
            return d / samplers.size();
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }
            if (other == null || this.getClass() != other.getClass()) {
                return false;
            }
            if (!super.equals(other)) {
                return false;
            }
            final AggregatedMetricSampler aggregatedMetricSampler = (AggregatedMetricSampler)other;
            return this.delegates.equals(aggregatedMetricSampler.delegates);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), this.delegates);
        }
    }
}
