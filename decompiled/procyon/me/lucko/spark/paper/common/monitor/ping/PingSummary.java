// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.ping;

import java.util.Arrays;

public final class PingSummary
{
    private final int[] values;
    private final int total;
    private final int max;
    private final int min;
    private final double mean;
    
    public PingSummary(final int[] values) {
        Arrays.sort(values);
        this.values = values;
        int total = 0;
        for (final int value : values) {
            total += value;
        }
        this.total = total;
        this.mean = total / (double)values.length;
        this.max = values[values.length - 1];
        this.min = values[0];
    }
    
    public int total() {
        return this.total;
    }
    
    public double mean() {
        return this.mean;
    }
    
    public int max() {
        return this.max;
    }
    
    public int min() {
        return this.min;
    }
    
    public int percentile(final double percentile) {
        if (percentile < 0.0 || percentile > 1.0) {
            throw new IllegalArgumentException("Invalid percentile " + percentile);
        }
        final int rank = (int)Math.ceil(percentile * (this.values.length - 1));
        return this.values[rank];
    }
    
    public double median() {
        return this.percentile(0.5);
    }
    
    public double percentile95th() {
        return this.percentile(0.95);
    }
}
