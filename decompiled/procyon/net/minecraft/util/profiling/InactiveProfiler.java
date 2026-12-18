// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import com.google.common.collect.ImmutableSet;
import org.apache.commons.lang3.tuple.Pair;
import java.util.Set;
import net.minecraft.util.profiling.metrics.MetricCategory;
import java.util.function.Supplier;

public class InactiveProfiler implements ProfileCollector
{
    public static final InactiveProfiler INSTANCE;
    
    private InactiveProfiler() {
    }
    
    @Override
    public void startTick() {
    }
    
    @Override
    public void endTick() {
    }
    
    @Override
    public void push(final String name) {
    }
    
    @Override
    public void push(final Supplier<String> nameSupplier) {
    }
    
    @Override
    public void markForCharting(final MetricCategory category) {
    }
    
    @Override
    public void pop() {
    }
    
    @Override
    public void popPush(final String name) {
    }
    
    @Override
    public void popPush(final Supplier<String> nameSupplier) {
    }
    
    @Override
    public Zone zone(final String name) {
        return Zone.INACTIVE;
    }
    
    @Override
    public Zone zone(final Supplier<String> name) {
        return Zone.INACTIVE;
    }
    
    @Override
    public void incrementCounter(final String counterName, final int increment) {
    }
    
    @Override
    public void incrementCounter(final Supplier<String> counterNameSupplier, final int increment) {
    }
    
    @Override
    public ProfileResults getResults() {
        return EmptyProfileResults.EMPTY;
    }
    
    @Override
    public ActiveProfiler.PathEntry getEntry(final String entryId) {
        return null;
    }
    
    @Override
    public Set<Pair<String, MetricCategory>> getChartedPaths() {
        return (Set<Pair<String, MetricCategory>>)ImmutableSet.of();
    }
    
    static {
        INSTANCE = new InactiveProfiler();
    }
}
