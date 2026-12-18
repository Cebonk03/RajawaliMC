// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler;

import java.util.concurrent.atomic.AtomicReference;

public class SamplerContainer implements AutoCloseable
{
    private final AtomicReference<Sampler> activeSampler;
    
    public SamplerContainer() {
        this.activeSampler = new AtomicReference<Sampler>();
    }
    
    public Sampler getActiveSampler() {
        return this.activeSampler.get();
    }
    
    public void setActiveSampler(final Sampler sampler) {
        if (!this.activeSampler.compareAndSet(null, sampler)) {
            throw new IllegalStateException("Attempted to set active sampler when another was already active!");
        }
    }
    
    public void unsetActiveSampler(final Sampler sampler) {
        this.activeSampler.compareAndSet(sampler, null);
    }
    
    public void stopActiveSampler(final boolean cancelled) {
        final Sampler sampler = this.activeSampler.getAndSet(null);
        if (sampler != null) {
            sampler.stop(cancelled);
        }
    }
    
    @Override
    public void close() {
        this.stopActiveSampler(true);
    }
}
