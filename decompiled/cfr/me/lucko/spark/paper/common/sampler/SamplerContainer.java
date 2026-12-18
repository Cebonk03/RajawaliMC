/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler;

import java.util.concurrent.atomic.AtomicReference;
import me.lucko.spark.paper.common.sampler.Sampler;

public class SamplerContainer
implements AutoCloseable {
    private final AtomicReference<Sampler> activeSampler = new AtomicReference();
    private static transient /* synthetic */ String oiufpQDsGy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Sampler getActiveSampler() {
        return this.activeSampler.get();
    }

    public void setActiveSampler(Sampler sampler) {
        if (!this.activeSampler.compareAndSet(null, sampler)) {
            throw new IllegalStateException("Attempted to set active sampler when another was already active!");
        }
    }

    public void unsetActiveSampler(Sampler sampler) {
        this.activeSampler.compareAndSet(sampler, null);
    }

    public void stopActiveSampler(boolean cancelled) {
        Sampler sampler = this.activeSampler.getAndSet(null);
        if (sampler != null) {
            sampler.stop(cancelled);
        }
    }

    @Override
    public void close() {
        this.stopActiveSampler(true);
    }
}

