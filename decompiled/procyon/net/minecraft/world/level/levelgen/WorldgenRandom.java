// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import java.util.function.LongFunction;
import net.minecraft.util.RandomSource;

public class WorldgenRandom extends LegacyRandomSource
{
    private final RandomSource randomSource;
    private int count;
    
    public WorldgenRandom(final RandomSource randomSource) {
        super(0L);
        this.randomSource = randomSource;
    }
    
    public int getCount() {
        return this.count;
    }
    
    @Override
    public RandomSource fork() {
        return this.randomSource.fork();
    }
    
    @Override
    public PositionalRandomFactory forkPositional() {
        return this.randomSource.forkPositional();
    }
    
    @Override
    public int next(final int bits) {
        ++this.count;
        final RandomSource randomSource = this.randomSource;
        int next;
        if (randomSource instanceof final LegacyRandomSource legacyRandomSource) {
            next = legacyRandomSource.next(bits);
        }
        else {
            next = (int)(this.randomSource.nextLong() >>> 64 - bits);
        }
        return next;
    }
    
    @Override
    public synchronized void setSeed(final long seed) {
        if (this.randomSource != null) {
            this.randomSource.setSeed(seed);
        }
    }
    
    public long setDecorationSeed(final long levelSeed, final int minChunkBlockX, final int minChunkBlockZ) {
        this.setSeed(levelSeed);
        final long l = this.nextLong() | 0x1L;
        final long l2 = this.nextLong() | 0x1L;
        final long l3 = minChunkBlockX * l + minChunkBlockZ * l2 ^ levelSeed;
        this.setSeed(l3);
        return l3;
    }
    
    public void setFeatureSeed(final long decorationSeed, final int index, final int decorationStep) {
        final long l = decorationSeed + index + 10000 * decorationStep;
        this.setSeed(l);
    }
    
    public void setLargeFeatureSeed(final long baseSeed, final int chunkX, final int chunkZ) {
        this.setSeed(baseSeed);
        final long randomLong = this.nextLong();
        final long randomLong2 = this.nextLong();
        final long l = chunkX * randomLong ^ chunkZ * randomLong2 ^ baseSeed;
        this.setSeed(l);
    }
    
    public void setLargeFeatureWithSalt(final long levelSeed, final int regionX, final int regionZ, final int salt) {
        final long l = regionX * 341873128712L + regionZ * 132897987541L + levelSeed + salt;
        this.setSeed(l);
    }
    
    public static RandomSource seedSlimeChunk(final int chunkX, final int chunkZ, final long levelSeed, final long salt) {
        return RandomSource.create(levelSeed + chunkX * chunkX * 4987142 + chunkX * 5947611 + chunkZ * chunkZ * 4392871L + chunkZ * 389711 ^ salt);
    }
    
    public enum Algorithm
    {
        LEGACY((LongFunction<RandomSource>)LegacyRandomSource::new), 
        XOROSHIRO((LongFunction<RandomSource>)XoroshiroRandomSource::new);
        
        private final LongFunction<RandomSource> constructor;
        
        private Algorithm(final LongFunction<RandomSource> constructor) {
            this.constructor = constructor;
        }
        
        public RandomSource newInstance(final long seed) {
            return this.constructor.apply(seed);
        }
    }
}
