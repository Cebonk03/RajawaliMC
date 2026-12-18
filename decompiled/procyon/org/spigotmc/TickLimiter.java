// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

public class TickLimiter
{
    private final int maxTime;
    private long startTime;
    
    public TickLimiter(final int maxTime) {
        this.maxTime = maxTime;
    }
    
    public void initTick() {
        this.startTime = System.currentTimeMillis();
    }
    
    public boolean shouldContinue() {
        final long remaining = System.currentTimeMillis() - this.startTime;
        return remaining < this.maxTime;
    }
}
