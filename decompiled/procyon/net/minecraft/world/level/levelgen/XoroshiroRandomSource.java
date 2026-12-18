// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Mth;
import com.mojang.serialization.Codec;
import net.minecraft.util.RandomSource;

public class XoroshiroRandomSource implements RandomSource
{
    private static final float FLOAT_UNIT = 5.9604645E-8f;
    private static final double DOUBLE_UNIT = 1.1102230246251565E-16;
    public static final Codec<XoroshiroRandomSource> CODEC;
    private Xoroshiro128PlusPlus randomNumberGenerator;
    private final MarsagliaPolarGaussian gaussianSource;
    
    public XoroshiroRandomSource(final long seed) {
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(RandomSupport.upgradeSeedTo128bit(seed));
    }
    
    public XoroshiroRandomSource(final RandomSupport.Seed128bit seed) {
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(seed);
    }
    
    public XoroshiroRandomSource(final long seedLo, final long seedHi) {
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(seedLo, seedHi);
    }
    
    private XoroshiroRandomSource(final Xoroshiro128PlusPlus randomNumberGenerator) {
        this.gaussianSource = new MarsagliaPolarGaussian(this);
        this.randomNumberGenerator = randomNumberGenerator;
    }
    
    @Override
    public RandomSource fork() {
        return new XoroshiroRandomSource(this.randomNumberGenerator.nextLong(), this.randomNumberGenerator.nextLong());
    }
    
    @Override
    public PositionalRandomFactory forkPositional() {
        return new XoroshiroPositionalRandomFactory(this.randomNumberGenerator.nextLong(), this.randomNumberGenerator.nextLong());
    }
    
    @Override
    public void setSeed(final long seed) {
        this.randomNumberGenerator = new Xoroshiro128PlusPlus(RandomSupport.upgradeSeedTo128bit(seed));
        this.gaussianSource.reset();
    }
    
    @Override
    public int nextInt() {
        return (int)this.randomNumberGenerator.nextLong();
    }
    
    @Override
    public int nextInt(final int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("Bound must be positive");
        }
        long l = Integer.toUnsignedLong(this.nextInt());
        long l2 = l * bound;
        long l3 = l2 & 0xFFFFFFFFL;
        if (l3 < bound) {
            for (int i = Integer.remainderUnsigned(~bound + 1, bound); l3 < i; l3 = (l2 & 0xFFFFFFFFL)) {
                l = Integer.toUnsignedLong(this.nextInt());
                l2 = l * bound;
            }
        }
        final long l4 = l2 >> 32;
        return (int)l4;
    }
    
    @Override
    public long nextLong() {
        return this.randomNumberGenerator.nextLong();
    }
    
    @Override
    public boolean nextBoolean() {
        return (this.randomNumberGenerator.nextLong() & 0x1L) != 0x0L;
    }
    
    @Override
    public float nextFloat() {
        return this.nextBits(24) * 5.9604645E-8f;
    }
    
    @Override
    public double nextDouble() {
        return this.nextBits(53) * 1.110223E-16f;
    }
    
    @Override
    public double nextGaussian() {
        return this.gaussianSource.nextGaussian();
    }
    
    @Override
    public void consumeCount(final int count) {
        for (int i = 0; i < count; ++i) {
            this.randomNumberGenerator.nextLong();
        }
    }
    
    private long nextBits(final int bits) {
        return this.randomNumberGenerator.nextLong() >>> 64 - bits;
    }
    
    static {
        CODEC = Xoroshiro128PlusPlus.CODEC.xmap(xoroshiro128PlusPlus -> new XoroshiroRandomSource(xoroshiro128PlusPlus), xoroshiroRandomSource -> xoroshiroRandomSource.randomNumberGenerator);
    }
    
    public static class XoroshiroPositionalRandomFactory implements PositionalRandomFactory
    {
        private final long seedLo;
        private final long seedHi;
        
        public XoroshiroPositionalRandomFactory(final long seedLo, final long seedHi) {
            this.seedLo = seedLo;
            this.seedHi = seedHi;
        }
        
        @Override
        public RandomSource at(final int x, final int y, final int z) {
            final long seed = Mth.getSeed(x, y, z);
            final long l = seed ^ this.seedLo;
            return new XoroshiroRandomSource(l, this.seedHi);
        }
        
        @Override
        public RandomSource fromHashOf(final String name) {
            final RandomSupport.Seed128bit seed128bit = RandomSupport.seedFromHashOf(name);
            return new XoroshiroRandomSource(seed128bit.xor(this.seedLo, this.seedHi));
        }
        
        @Override
        public RandomSource fromSeed(final long seed) {
            return new XoroshiroRandomSource(seed ^ this.seedLo, seed ^ this.seedHi);
        }
        
        @VisibleForTesting
        @Override
        public void parityConfigString(final StringBuilder builder) {
            builder.append("seedLo: ").append(this.seedLo).append(", seedHi: ").append(this.seedHi);
        }
    }
}
