// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;
import java.util.concurrent.atomic.AtomicLong;

@Deprecated
public class ThreadSafeLegacyRandomSource implements BitRandomSource
{
    private static final int MODULUS_BITS = 48;
    private static final long MODULUS_MASK = 281474976710655L;
    private static final long MULTIPLIER = 25214903917L;
    private static final long INCREMENT = 11L;
    private final AtomicLong seed;
    private final MarsagliaPolarGaussian gaussianSource;
    
    public ThreadSafeLegacyRandomSource(final long seed) {
        this.seed = new AtomicLong();
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.setSeed(seed);
    }
    
    @Override
    public RandomSource fork() {
        return new ThreadSafeLegacyRandomSource(this.nextLong());
    }
    
    @Override
    public PositionalRandomFactory forkPositional() {
        return new LegacyRandomSource.LegacyPositionalRandomFactory(this.nextLong());
    }
    
    @Override
    public void setSeed(final long seed) {
        this.seed.set((seed ^ 0x5DEECE66DL) & 0xFFFFFFFFFFFFL);
    }
    
    @Override
    public int next(final int size) {
        long l;
        long l2;
        do {
            l = this.seed.get();
            l2 = (l * 25214903917L + 11L & 0xFFFFFFFFFFFFL);
        } while (!this.seed.compareAndSet(l, l2));
        return (int)(l2 >>> 48 - size);
    }
    
    @Override
    public double nextGaussian() {
        return this.gaussianSource.nextGaussian();
    }
}
