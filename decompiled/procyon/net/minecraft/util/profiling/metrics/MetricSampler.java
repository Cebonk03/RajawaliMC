// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics;

import java.util.function.Consumer;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import java.util.Locale;
import java.util.function.ToDoubleFunction;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBuf;
import java.util.function.DoubleSupplier;

public class MetricSampler
{
    private final String name;
    private final MetricCategory category;
    private final DoubleSupplier sampler;
    private final ByteBuf ticks;
    private final ByteBuf values;
    private volatile boolean isRunning;
    private final Runnable beforeTick;
    final ThresholdTest thresholdTest;
    private double currentValue;
    
    protected MetricSampler(final String name, final MetricCategory category, final DoubleSupplier sampler, final Runnable beforeTick, final ThresholdTest thresholdTest) {
        this.name = name;
        this.category = category;
        this.beforeTick = beforeTick;
        this.sampler = sampler;
        this.thresholdTest = thresholdTest;
        this.values = ByteBufAllocator.DEFAULT.buffer();
        this.ticks = ByteBufAllocator.DEFAULT.buffer();
        this.isRunning = true;
    }
    
    public static MetricSampler create(final String name, final MetricCategory category, final DoubleSupplier sampler) {
        return new MetricSampler(name, category, sampler, null, null);
    }
    
    public static <T> MetricSampler create(final String name, final MetricCategory category, final T context, final ToDoubleFunction<T> sampler) {
        return builder(name, category, sampler, context).build();
    }
    
    public static <T> MetricSamplerBuilder<T> builder(final String name, final MetricCategory category, final ToDoubleFunction<T> sampler, final T context) {
        if (sampler == null) {
            throw new IllegalStateException();
        }
        return new MetricSamplerBuilder<T>(name, category, sampler, context);
    }
    
    public void onStartTick() {
        if (!this.isRunning) {
            throw new IllegalStateException("Not running");
        }
        if (this.beforeTick != null) {
            this.beforeTick.run();
        }
    }
    
    public void onEndTick(final int tickTime) {
        this.verifyRunning();
        this.currentValue = this.sampler.getAsDouble();
        this.values.writeDouble(this.currentValue);
        this.ticks.writeInt(tickTime);
    }
    
    public void onFinished() {
        this.verifyRunning();
        this.values.release();
        this.ticks.release();
        this.isRunning = false;
    }
    
    private void verifyRunning() {
        if (!this.isRunning) {
            throw new IllegalStateException(String.format(Locale.ROOT, "Sampler for metric %s not started!", this.name));
        }
    }
    
    DoubleSupplier getSampler() {
        return this.sampler;
    }
    
    public String getName() {
        return this.name;
    }
    
    public MetricCategory getCategory() {
        return this.category;
    }
    
    public SamplerResult result() {
        final Int2DoubleMap map = (Int2DoubleMap)new Int2DoubleOpenHashMap();
        int i = Integer.MIN_VALUE;
        int i2 = Integer.MIN_VALUE;
        while (this.values.isReadable(8)) {
            final int _int = this.ticks.readInt();
            if (i == Integer.MIN_VALUE) {
                i = _int;
            }
            map.put(_int, this.values.readDouble());
            i2 = _int;
        }
        return new SamplerResult(i, i2, map);
    }
    
    public boolean triggersThreshold() {
        return this.thresholdTest != null && this.thresholdTest.test(this.currentValue);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final MetricSampler metricSampler = (MetricSampler)other;
            return this.name.equals(metricSampler.name) && this.category.equals(metricSampler.category);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.name.hashCode();
    }
    
    public static class MetricSamplerBuilder<T>
    {
        private final String name;
        private final MetricCategory category;
        private final DoubleSupplier sampler;
        private final T context;
        private Runnable beforeTick;
        private ThresholdTest thresholdTest;
        
        public MetricSamplerBuilder(final String name, final MetricCategory category, final ToDoubleFunction<T> sampler, final T context) {
            this.name = name;
            this.category = category;
            this.sampler = (() -> sampler.applyAsDouble(context));
            this.context = context;
        }
        
        public MetricSamplerBuilder<T> withBeforeTick(final Consumer<T> beforeTick) {
            this.beforeTick = (() -> beforeTick.accept(this.context));
            return this;
        }
        
        public MetricSamplerBuilder<T> withThresholdAlert(final ThresholdTest thresholdTest) {
            this.thresholdTest = thresholdTest;
            return this;
        }
        
        public MetricSampler build() {
            return new MetricSampler(this.name, this.category, this.sampler, this.beforeTick, this.thresholdTest);
        }
    }
    
    public static class SamplerResult
    {
        private final Int2DoubleMap recording;
        private final int firstTick;
        private final int lastTick;
        
        public SamplerResult(final int firstTick, final int lastTick, final Int2DoubleMap recording) {
            this.firstTick = firstTick;
            this.lastTick = lastTick;
            this.recording = recording;
        }
        
        public double valueAtTick(final int tick) {
            return this.recording.get(tick);
        }
        
        public int getFirstTick() {
            return this.firstTick;
        }
        
        public int getLastTick() {
            return this.lastTick;
        }
    }
    
    public static class ValueIncreasedByPercentage implements ThresholdTest
    {
        private final float percentageIncreaseThreshold;
        private double previousValue;
        
        public ValueIncreasedByPercentage(final float percentageIncreaseThreshold) {
            this.previousValue = Double.MIN_VALUE;
            this.percentageIncreaseThreshold = percentageIncreaseThreshold;
        }
        
        @Override
        public boolean test(final double value) {
            final boolean flag = this.previousValue != Double.MIN_VALUE && value > this.previousValue && (value - this.previousValue) / this.previousValue >= this.percentageIncreaseThreshold;
            this.previousValue = value;
            return flag;
        }
    }
    
    public interface ThresholdTest
    {
        boolean test(final double p0);
    }
}
