// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.util;

import java.util.Arrays;
import java.util.Iterator;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.math.BigDecimal;
import java.util.Queue;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;

public class RollingAverage implements DoubleAverageInfo
{
    private final Queue<BigDecimal> samples;
    private final int windowSize;
    private BigDecimal total;
    
    public RollingAverage(final int windowSize) {
        this.total = BigDecimal.ZERO;
        this.windowSize = windowSize;
        this.samples = new ArrayDeque<BigDecimal>(this.windowSize + 1);
    }
    
    public int getSamples() {
        synchronized (this) {
            return this.samples.size();
        }
    }
    
    public void add(final BigDecimal num) {
        synchronized (this) {
            this.total = this.total.add(num);
            this.samples.add(num);
            if (this.samples.size() > this.windowSize) {
                this.total = this.total.subtract(this.samples.remove());
            }
        }
    }
    
    @Override
    public double mean() {
        synchronized (this) {
            if (this.samples.isEmpty()) {
                return 0.0;
            }
            final BigDecimal divisor = BigDecimal.valueOf(this.samples.size());
            return this.total.divide(divisor, 30, RoundingMode.HALF_UP).doubleValue();
        }
    }
    
    @Override
    public double max() {
        synchronized (this) {
            BigDecimal max = null;
            for (final BigDecimal sample : this.samples) {
                if (max == null || sample.compareTo(max) > 0) {
                    max = sample;
                }
            }
            return (max == null) ? 0.0 : max.doubleValue();
        }
    }
    
    @Override
    public double min() {
        synchronized (this) {
            BigDecimal min = null;
            for (final BigDecimal sample : this.samples) {
                if (min == null || sample.compareTo(min) < 0) {
                    min = sample;
                }
            }
            return (min == null) ? 0.0 : min.doubleValue();
        }
    }
    
    @Override
    public double percentile(final double percentile) {
        if (percentile < 0.0 || percentile > 1.0) {
            throw new IllegalArgumentException("Invalid percentile " + percentile);
        }
        final BigDecimal[] sortedSamples;
        synchronized (this) {
            if (this.samples.isEmpty()) {
                return 0.0;
            }
            sortedSamples = this.samples.toArray(new BigDecimal[0]);
        }
        Arrays.sort(sortedSamples);
        final int rank = (int)Math.ceil(percentile * (sortedSamples.length - 1));
        return sortedSamples[rank].doubleValue();
    }
}
