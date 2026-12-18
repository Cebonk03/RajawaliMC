// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debugchart;

public class LocalSampleLogger extends AbstractSampleLogger implements SampleStorage
{
    public static final int CAPACITY = 240;
    private final long[][] samples;
    private int start;
    private int size;
    
    public LocalSampleLogger(final int size) {
        this(size, new long[size]);
    }
    
    public LocalSampleLogger(final int size, final long[] defaults) {
        super(size, defaults);
        this.samples = new long[240][size];
    }
    
    @Override
    protected void useSample() {
        final int i = this.wrapIndex(this.start + this.size);
        System.arraycopy(super.sample, 0, this.samples[i], 0, super.sample.length);
        if (this.size < 240) {
            ++this.size;
        }
        else {
            this.start = this.wrapIndex(this.start + 1);
        }
    }
    
    @Override
    public int capacity() {
        return this.samples.length;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public long get(final int index) {
        return this.get(index, 0);
    }
    
    @Override
    public long get(final int index, final int dimension) {
        if (index < 0 || index >= this.size) {
            throw new IndexOutOfBoundsException(index + " out of bounds for length " + this.size);
        }
        final long[] longs = this.samples[this.wrapIndex(this.start + index)];
        if (dimension >= 0 && dimension < longs.length) {
            return longs[dimension];
        }
        throw new IndexOutOfBoundsException(dimension + " out of bounds for dimensions " + longs.length);
    }
    
    private int wrapIndex(final int index) {
        return index % 240;
    }
    
    @Override
    public void reset() {
        this.start = 0;
        this.size = 0;
    }
}
