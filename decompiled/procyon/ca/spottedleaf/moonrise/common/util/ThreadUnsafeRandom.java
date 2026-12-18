// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.MarsagliaPolarGaussian;
import net.minecraft.world.level.levelgen.BitRandomSource;

public class ThreadUnsafeRandom implements BitRandomSource
{
    private static final long MULTIPLIER = 25214903917L;
    private static final long ADDEND = 11L;
    private static final int BITS = 48;
    private static final long MASK = 281474976710655L;
    private long value;
    private final MarsagliaPolarGaussian gaussianSource;
    
    public ThreadUnsafeRandom(final long seed) {
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.setSeed(seed);
    }
    
    @Override
    public void setSeed(final long seed) {
        this.value = ((seed ^ 0x5DEECE66DL) & 0xFFFFFFFFFFFFL);
        this.gaussianSource.reset();
    }
    
    private long advanceSeed() {
        return this.value = (this.value * 25214903917L + 11L & 0xFFFFFFFFFFFFL);
    }
    
    @Override
    public int next(final int bits) {
        return (int)(this.advanceSeed() >>> 48 - bits);
    }
    
    @Override
    public int nextInt() {
        final long seed = this.advanceSeed();
        return (int)(seed >>> 16);
    }
    
    @Override
    public double nextGaussian() {
        return this.gaussianSource.nextGaussian();
    }
    
    @Override
    public RandomSource fork() {
        return new ThreadUnsafeRandom(this.nextLong());
    }
    
    @Override
    public PositionalRandomFactory forkPositional() {
        return new ThreadUnsafeRandomPositionalFactory(this.nextLong());
    }
    
    public static final class ThreadUnsafeRandomPositionalFactory implements PositionalRandomFactory
    {
        private final long seed;
        
        public ThreadUnsafeRandomPositionalFactory(final long seed) {
            this.seed = seed;
        }
        
        public long getSeed() {
            return this.seed;
        }
        
        @Override
        public RandomSource fromHashOf(final String string) {
            return new ThreadUnsafeRandom((long)string.hashCode() ^ this.seed);
        }
        
        @Override
        public RandomSource fromSeed(final long seed) {
            return new ThreadUnsafeRandom(seed);
        }
        
        @Override
        public RandomSource at(final int x, final int y, final int z) {
            return new ThreadUnsafeRandom(Mth.getSeed(x, y, z) ^ this.seed);
        }
        
        @Override
        public void parityConfigString(final StringBuilder stringBuilder) {
            stringBuilder.append("ThreadUnsafeRandomPositionalFactory{").append(this.seed).append('}');
        }
    }
}
