// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Mth;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.util.RandomSource;
import java.util.concurrent.atomic.AtomicLong;

public class LegacyRandomSource implements BitRandomSource
{
    private static final int MODULUS_BITS = 48;
    private static final long MODULUS_MASK = 281474976710655L;
    private static final long MULTIPLIER = 25214903917L;
    private static final long INCREMENT = 11L;
    private final AtomicLong seed;
    private final MarsagliaPolarGaussian gaussianSource;
    
    public LegacyRandomSource(final long seed) {
        this.seed = new AtomicLong();
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.setSeed(seed);
    }
    
    @Override
    public RandomSource fork() {
        return new LegacyRandomSource(this.nextLong());
    }
    
    @Override
    public PositionalRandomFactory forkPositional() {
        return new LegacyPositionalRandomFactory(this.nextLong());
    }
    
    @Override
    public void setSeed(final long seed) {
        if (!this.seed.compareAndSet(this.seed.get(), (seed ^ 0x5DEECE66DL) & 0xFFFFFFFFFFFFL)) {
            throw ThreadingDetector.makeThreadingException("LegacyRandomSource", null);
        }
        this.gaussianSource.reset();
    }
    
    @Override
    public int next(final int size) {
        final long l = this.seed.get();
        final long l2 = l * 25214903917L + 11L & 0xFFFFFFFFFFFFL;
        if (!this.seed.compareAndSet(l, l2)) {
            throw ThreadingDetector.makeThreadingException("LegacyRandomSource", null);
        }
        return (int)(l2 >> 48 - size);
    }
    
    @Override
    public double nextGaussian() {
        return this.gaussianSource.nextGaussian();
    }
    
    public static class LegacyPositionalRandomFactory implements PositionalRandomFactory
    {
        private final long seed;
        
        public LegacyPositionalRandomFactory(final long seed) {
            this.seed = seed;
        }
        
        @Override
        public RandomSource at(final int x, final int y, final int z) {
            final long seed = Mth.getSeed(x, y, z);
            final long l = seed ^ this.seed;
            return new LegacyRandomSource(l);
        }
        
        @Override
        public RandomSource fromHashOf(final String name) {
            final int hashCode = name.hashCode();
            return new LegacyRandomSource((long)hashCode ^ this.seed);
        }
        
        @Override
        public RandomSource fromSeed(final long seed) {
            return new LegacyRandomSource(seed);
        }
        
        @VisibleForTesting
        @Override
        public void parityConfigString(final StringBuilder builder) {
            builder.append("LegacyPositionalRandomFactory{").append(this.seed).append("}");
        }
    }
}
