// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;

public class SingleThreadedRandomSource implements BitRandomSource
{
    private static final int MODULUS_BITS = 48;
    private static final long MODULUS_MASK = 281474976710655L;
    private static final long MULTIPLIER = 25214903917L;
    private static final long INCREMENT = 11L;
    private long seed;
    private final MarsagliaPolarGaussian gaussianSource;
    
    public SingleThreadedRandomSource(final long seed) {
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.setSeed(seed);
    }
    
    @Override
    public RandomSource fork() {
        return new SingleThreadedRandomSource(this.nextLong());
    }
    
    @Override
    public PositionalRandomFactory forkPositional() {
        return new LegacyRandomSource.LegacyPositionalRandomFactory(this.nextLong());
    }
    
    @Override
    public void setSeed(final long seed) {
        this.seed = ((seed ^ 0x5DEECE66DL) & 0xFFFFFFFFFFFFL);
        this.gaussianSource.reset();
    }
    
    @Override
    public int next(final int size) {
        final long l = this.seed * 25214903917L + 11L & 0xFFFFFFFFFFFFL;
        this.seed = l;
        return (int)(l >> 48 - size);
    }
    
    @Override
    public double nextGaussian() {
        return this.gaussianSource.nextGaussian();
    }
}
