// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.misc;

public final class AllocatingRateLimiter
{
    private final long maxGranularity;
    private double allocation;
    private long lastAllocationUpdate;
    private double takeCarry;
    private long lastTakeUpdate;
    
    public AllocatingRateLimiter(final long maxGranularity) {
        this.allocation = 0.0;
        this.takeCarry = 0.0;
        this.maxGranularity = maxGranularity;
    }
    
    public void reset(final long time) {
        this.allocation = 0.0;
        this.lastAllocationUpdate = time;
        this.takeCarry = 0.0;
        this.lastTakeUpdate = time;
    }
    
    public void tickAllocation(final long time, final double rate, final double maxAllocation) {
        final long diff = Math.min(this.maxGranularity, time - this.lastAllocationUpdate);
        this.lastAllocationUpdate = time;
        this.allocation = Math.min(maxAllocation - this.takeCarry, this.allocation + rate * (diff * 1.0E-9));
    }
    
    public long previewAllocation(final long time, final double rate, final long maxTake) {
        if (maxTake < 1L) {
            return 0L;
        }
        final long diff = Math.min(this.maxGranularity, time - this.lastTakeUpdate);
        final double take = Math.min(Math.min(maxTake - this.takeCarry, this.allocation), rate * (diff * 1.0E-9));
        return (long)Math.floor(this.takeCarry + take);
    }
    
    public long takeAllocation(final long time, final double rate, final long maxTake) {
        if (maxTake < 1L) {
            return 0L;
        }
        double ret = this.takeCarry;
        final long diff = Math.min(this.maxGranularity, time - this.lastTakeUpdate);
        this.lastTakeUpdate = time;
        final double take = Math.min(Math.min(maxTake - this.takeCarry, this.allocation), rate * (diff * 1.0E-9));
        ret += take;
        this.allocation -= take;
        final long retInteger = (long)Math.floor(ret);
        this.takeCarry = ret - retInteger;
        return retInteger;
    }
}
