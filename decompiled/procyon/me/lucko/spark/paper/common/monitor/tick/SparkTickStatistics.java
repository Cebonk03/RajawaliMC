// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor.tick;

import java.util.concurrent.TimeUnit;
import me.lucko.spark.api.statistic.misc.DoubleAverageInfo;
import java.math.RoundingMode;
import me.lucko.spark.paper.common.util.RollingAverage;
import java.math.BigDecimal;
import me.lucko.spark.paper.common.tick.TickReporter;
import me.lucko.spark.paper.common.tick.TickHook;

public class SparkTickStatistics implements TickHook.Callback, TickReporter.Callback, TickStatistics
{
    private static final long SEC_IN_NANO;
    private static final int TPS = 20;
    private static final int TPS_SAMPLE_INTERVAL = 20;
    private static final BigDecimal TPS_BASE;
    private final TpsRollingAverage tps5Sec;
    private final TpsRollingAverage tps10Sec;
    private final TpsRollingAverage tps1Min;
    private final TpsRollingAverage tps5Min;
    private final TpsRollingAverage tps15Min;
    private final TpsRollingAverage[] tpsAverages;
    private boolean durationSupported;
    private final RollingAverage tickDuration10Sec;
    private final RollingAverage tickDuration1Min;
    private final RollingAverage tickDuration5Min;
    private final RollingAverage[] tickDurationAverages;
    private long last;
    
    public SparkTickStatistics() {
        this.tps5Sec = new TpsRollingAverage(5);
        this.tps10Sec = new TpsRollingAverage(10);
        this.tps1Min = new TpsRollingAverage(60);
        this.tps5Min = new TpsRollingAverage(300);
        this.tps15Min = new TpsRollingAverage(900);
        this.tpsAverages = new TpsRollingAverage[] { this.tps5Sec, this.tps10Sec, this.tps1Min, this.tps5Min, this.tps15Min };
        this.durationSupported = false;
        this.tickDuration10Sec = new RollingAverage(200);
        this.tickDuration1Min = new RollingAverage(1200);
        this.tickDuration5Min = new RollingAverage(6000);
        this.tickDurationAverages = new RollingAverage[] { this.tickDuration10Sec, this.tickDuration1Min, this.tickDuration5Min };
        this.last = 0L;
    }
    
    @Override
    public boolean isDurationSupported() {
        return this.durationSupported;
    }
    
    @Override
    public void onTick(final int currentTick) {
        if (currentTick % 20 != 0) {
            return;
        }
        final long now = System.nanoTime();
        if (this.last == 0L) {
            this.last = now;
            return;
        }
        final long diff = now - this.last;
        if (diff <= 0L) {
            return;
        }
        final BigDecimal currentTps = SparkTickStatistics.TPS_BASE.divide(new BigDecimal(diff), 30, RoundingMode.HALF_UP);
        final BigDecimal total = currentTps.multiply(new BigDecimal(diff));
        for (final TpsRollingAverage rollingAverage : this.tpsAverages) {
            rollingAverage.add(currentTps, diff, total);
        }
        this.last = now;
    }
    
    @Override
    public void onTick(final double duration) {
        this.durationSupported = true;
        final BigDecimal decimal = new BigDecimal(duration);
        for (final RollingAverage rollingAverage : this.tickDurationAverages) {
            rollingAverage.add(decimal);
        }
    }
    
    @Override
    public double tps5Sec() {
        return this.tps5Sec.getAverage();
    }
    
    @Override
    public double tps10Sec() {
        return this.tps10Sec.getAverage();
    }
    
    @Override
    public double tps1Min() {
        return this.tps1Min.getAverage();
    }
    
    @Override
    public double tps5Min() {
        return this.tps5Min.getAverage();
    }
    
    @Override
    public double tps15Min() {
        return this.tps15Min.getAverage();
    }
    
    @Override
    public DoubleAverageInfo duration10Sec() {
        if (!this.durationSupported) {
            return null;
        }
        return this.tickDuration10Sec;
    }
    
    @Override
    public DoubleAverageInfo duration1Min() {
        if (!this.durationSupported) {
            return null;
        }
        return this.tickDuration1Min;
    }
    
    @Override
    public DoubleAverageInfo duration5Min() {
        if (!this.durationSupported) {
            return null;
        }
        return this.tickDuration5Min;
    }
    
    static {
        SEC_IN_NANO = TimeUnit.SECONDS.toNanos(1L);
        TPS_BASE = new BigDecimal(SparkTickStatistics.SEC_IN_NANO).multiply(new BigDecimal(20));
    }
    
    public static final class TpsRollingAverage
    {
        private final int size;
        private long time;
        private BigDecimal total;
        private int index;
        private final BigDecimal[] samples;
        private final long[] times;
        
        TpsRollingAverage(final int size) {
            this.index = 0;
            this.size = size;
            this.time = size * SparkTickStatistics.SEC_IN_NANO;
            this.total = new BigDecimal(20).multiply(new BigDecimal(SparkTickStatistics.SEC_IN_NANO)).multiply(new BigDecimal(size));
            this.samples = new BigDecimal[size];
            this.times = new long[size];
            for (int i = 0; i < size; ++i) {
                this.samples[i] = new BigDecimal(20);
                this.times[i] = SparkTickStatistics.SEC_IN_NANO;
            }
        }
        
        public void add(final BigDecimal x, final long t, final BigDecimal total) {
            this.time -= this.times[this.index];
            this.total = this.total.subtract(this.samples[this.index].multiply(new BigDecimal(this.times[this.index])));
            this.samples[this.index] = x;
            this.times[this.index] = t;
            this.time += t;
            this.total = this.total.add(total);
            if (++this.index == this.size) {
                this.index = 0;
            }
        }
        
        public double getAverage() {
            return this.total.divide(new BigDecimal(this.time), 30, RoundingMode.HALF_UP).doubleValue();
        }
    }
}
