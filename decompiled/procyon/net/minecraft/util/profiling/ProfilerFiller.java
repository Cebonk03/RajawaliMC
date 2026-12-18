// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import net.minecraft.util.profiling.metrics.MetricCategory;
import java.util.function.Supplier;

public interface ProfilerFiller
{
    public static final String ROOT = "root";
    
    void startTick();
    
    void endTick();
    
    void push(final String p0);
    
    void push(final Supplier<String> p0);
    
    void pop();
    
    void popPush(final String p0);
    
    void popPush(final Supplier<String> p0);
    
    default void addZoneText(final String text) {
    }
    
    default void addZoneValue(final long value) {
    }
    
    default void setZoneColor(final int color) {
    }
    
    default Zone zone(final String name) {
        this.push(name);
        return new Zone(this);
    }
    
    default Zone zone(final Supplier<String> name) {
        this.push(name);
        return new Zone(this);
    }
    
    void markForCharting(final MetricCategory p0);
    
    default void incrementCounter(final String entryId) {
        this.incrementCounter(entryId, 1);
    }
    
    void incrementCounter(final String p0, final int p1);
    
    default void incrementCounter(final Supplier<String> entryIdSupplier) {
        this.incrementCounter(entryIdSupplier, 1);
    }
    
    void incrementCounter(final Supplier<String> p0, final int p1);
    
    default ProfilerFiller combine(final ProfilerFiller first, final ProfilerFiller second) {
        if (first == InactiveProfiler.INSTANCE) {
            return second;
        }
        return (second == InactiveProfiler.INSTANCE) ? first : new CombinedProfileFiller(first, second);
    }
    
    public static class CombinedProfileFiller implements ProfilerFiller
    {
        private final ProfilerFiller first;
        private final ProfilerFiller second;
        
        public CombinedProfileFiller(final ProfilerFiller first, final ProfilerFiller second) {
            this.first = first;
            this.second = second;
        }
        
        @Override
        public void startTick() {
            this.first.startTick();
            this.second.startTick();
        }
        
        @Override
        public void endTick() {
            this.first.endTick();
            this.second.endTick();
        }
        
        @Override
        public void push(final String name) {
            this.first.push(name);
            this.second.push(name);
        }
        
        @Override
        public void push(final Supplier<String> nameSupplier) {
            this.first.push(nameSupplier);
            this.second.push(nameSupplier);
        }
        
        @Override
        public void markForCharting(final MetricCategory category) {
            this.first.markForCharting(category);
            this.second.markForCharting(category);
        }
        
        @Override
        public void pop() {
            this.first.pop();
            this.second.pop();
        }
        
        @Override
        public void popPush(final String name) {
            this.first.popPush(name);
            this.second.popPush(name);
        }
        
        @Override
        public void popPush(final Supplier<String> nameSupplier) {
            this.first.popPush(nameSupplier);
            this.second.popPush(nameSupplier);
        }
        
        @Override
        public void incrementCounter(final String counterName, final int increment) {
            this.first.incrementCounter(counterName, increment);
            this.second.incrementCounter(counterName, increment);
        }
        
        @Override
        public void incrementCounter(final Supplier<String> counterNameSupplier, final int increment) {
            this.first.incrementCounter(counterNameSupplier, increment);
            this.second.incrementCounter(counterNameSupplier, increment);
        }
        
        @Override
        public void addZoneText(final String text) {
            this.first.addZoneText(text);
            this.second.addZoneText(text);
        }
        
        @Override
        public void addZoneValue(final long value) {
            this.first.addZoneValue(value);
            this.second.addZoneValue(value);
        }
        
        @Override
        public void setZoneColor(final int color) {
            this.first.setZoneColor(color);
            this.second.setZoneColor(color);
        }
    }
}
