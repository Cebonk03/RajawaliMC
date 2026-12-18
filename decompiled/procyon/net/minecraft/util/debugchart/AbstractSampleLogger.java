// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debugchart;

public abstract class AbstractSampleLogger implements SampleLogger
{
    protected final long[] defaults;
    protected final long[] sample;
    
    protected AbstractSampleLogger(final int size, final long[] defaults) {
        if (defaults.length != size) {
            throw new IllegalArgumentException("defaults have incorrect length of " + defaults.length);
        }
        this.sample = new long[size];
        this.defaults = defaults;
    }
    
    @Override
    public void logFullSample(final long[] sample) {
        System.arraycopy(sample, 0, this.sample, 0, sample.length);
        this.useSample();
        this.resetSample();
    }
    
    @Override
    public void logSample(final long value) {
        this.sample[0] = value;
        this.useSample();
        this.resetSample();
    }
    
    @Override
    public void logPartialSample(final long value, final int index) {
        if (index >= 1 && index < this.sample.length) {
            this.sample[index] = value;
            return;
        }
        throw new IndexOutOfBoundsException(index + " out of bounds for dimensions " + this.sample.length);
    }
    
    protected abstract void useSample();
    
    protected void resetSample() {
        System.arraycopy(this.defaults, 0, this.sample, 0, this.defaults.length);
    }
}
