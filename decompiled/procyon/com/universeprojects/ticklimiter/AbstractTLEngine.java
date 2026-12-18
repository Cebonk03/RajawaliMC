// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.ticklimiter;

public abstract class AbstractTLEngine
{
    public double tickThreshold;
    
    public AbstractTLEngine(final double tickThreshold) {
        this.tickThreshold = tickThreshold;
    }
    
    public boolean doTick(final int tickCount, final int ticksToSkip) {
        return tickCount % ticksToSkip == 0;
    }
}
