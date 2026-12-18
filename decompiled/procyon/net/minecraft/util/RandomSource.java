// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import io.netty.util.internal.ThreadLocalRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.ThreadSafeLegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;

public interface RandomSource
{
    @Deprecated
    public static final double GAUSSIAN_SPREAD_FACTOR = 2.297;
    
    default RandomSource create() {
        return create(RandomSupport.generateUniqueSeed());
    }
    
    @Deprecated
    default RandomSource createThreadSafe() {
        return new ThreadSafeLegacyRandomSource(RandomSupport.generateUniqueSeed());
    }
    
    default RandomSource create(final long seed) {
        return new LegacyRandomSource(seed);
    }
    
    default RandomSource createNewThreadLocalInstance() {
        return new SingleThreadedRandomSource(ThreadLocalRandom.current().nextLong());
    }
    
    RandomSource fork();
    
    PositionalRandomFactory forkPositional();
    
    void setSeed(final long p0);
    
    int nextInt();
    
    int nextInt(final int p0);
    
    default int nextIntBetweenInclusive(final int min, final int max) {
        return this.nextInt(max - min + 1) + min;
    }
    
    long nextLong();
    
    boolean nextBoolean();
    
    float nextFloat();
    
    double nextDouble();
    
    double nextGaussian();
    
    default double triangle(final double center, final double maxDeviation) {
        return center + maxDeviation * (this.nextDouble() - this.nextDouble());
    }
    
    default float triangle(final float center, final float maxDeviation) {
        return center + maxDeviation * (this.nextFloat() - this.nextFloat());
    }
    
    default void consumeCount(final int count) {
        for (int i = 0; i < count; ++i) {
            this.nextInt();
        }
    }
    
    default int nextInt(final int origin, final int bound) {
        if (origin >= bound) {
            throw new IllegalArgumentException("bound - origin is non positive");
        }
        return origin + this.nextInt(bound - origin);
    }
}
