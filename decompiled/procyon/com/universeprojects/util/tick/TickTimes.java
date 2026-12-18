// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.tick;

public final class TickTimes
{
    private final long[] times;
    
    public TickTimes(final int length) {
        this.times = new long[length];
    }
    
    public void add(final int index, final long time) {
        this.times[index % this.times.length] = time;
    }
    
    public long[] getTimes() {
        return this.times.clone();
    }
    
    public double getAverage() {
        long total = 0L;
        for (final long value : this.times) {
            total += value;
        }
        return total / (double)this.times.length * 1.0E-6;
    }
}
