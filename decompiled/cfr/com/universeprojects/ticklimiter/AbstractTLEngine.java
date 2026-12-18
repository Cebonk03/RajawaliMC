/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.ticklimiter;

public abstract class AbstractTLEngine {
    public double tickThreshold;

    public AbstractTLEngine(double tickThreshold) {
        this.tickThreshold = tickThreshold;
    }

    public boolean doTick(int tickCount, int ticksToSkip) {
        return tickCount % ticksToSkip == 0;
    }
}

