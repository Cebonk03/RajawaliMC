// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.secureseed;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import java.util.Arrays;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class WorldgenCryptoRandom extends WorldgenRandom
{
    private static final long[] HASHED_ZERO_SEED;
    private static final ThreadLocal<long[]> LAST_SEEN_WORLD_SEED;
    private static final ThreadLocal<long[]> HASHED_WORLD_SEED;
    private final long[] worldSeed;
    private final long[] randomBits;
    private int randomBitIndex;
    private static final int MAX_RANDOM_BIT_INDEX = 512;
    private static final int LOG2_MAX_RANDOM_BIT_INDEX = 9;
    private long counter;
    private final long[] message;
    private final long[] cachedInternalState;
    
    public WorldgenCryptoRandom(final int x, final int z, final Globals.Salt typeSalt, final long salt) {
        super(new LegacyRandomSource(0L));
        this.worldSeed = new long[16];
        this.randomBits = new long[8];
        this.message = new long[16];
        this.cachedInternalState = new long[16];
        if (typeSalt != null) {
            this.setSecureSeed(x, z, typeSalt, salt);
        }
    }
    
    public void setSecureSeed(final int x, final int z, final Globals.Salt typeSalt, final long salt) {
        System.arraycopy(Globals.WORLD_SEED, 0, this.worldSeed, 0, 16);
        this.message[0] = ((long)x << 32 | ((long)z & 0xFFFFFFFFL));
        this.message[1] = ((long)Globals.DIMENSION_THREAD_LOCAL.get() << 32 | (salt & 0xFFFFFFFFL));
        this.message[2] = typeSalt.ordinal();
        this.message[3] = (this.counter = 0L);
        this.randomBitIndex = 512;
    }
    
    private long[] getHashedWorldSeed() {
        if (!Arrays.equals(this.worldSeed, WorldgenCryptoRandom.LAST_SEEN_WORLD_SEED.get())) {
            WorldgenCryptoRandom.HASHED_WORLD_SEED.set(Hashing.hashWorldSeed(this.worldSeed));
            System.arraycopy(this.worldSeed, 0, WorldgenCryptoRandom.LAST_SEEN_WORLD_SEED.get(), 0, 16);
        }
        return WorldgenCryptoRandom.HASHED_WORLD_SEED.get();
    }
    
    private void moreRandomBits() {
        this.message[3] = this.counter++;
        System.arraycopy(this.getHashedWorldSeed(), 0, this.randomBits, 0, 8);
        Hashing.hash(this.message, this.randomBits, this.cachedInternalState, 64L, true);
    }
    
    private long getBits(final int count) {
        if (this.randomBitIndex >= 512) {
            this.moreRandomBits();
            this.randomBitIndex -= 512;
        }
        int alignment = this.randomBitIndex & 0x3F;
        if (this.randomBitIndex >>> 6 == this.randomBitIndex + count >>> 6) {
            final long result = this.randomBits[this.randomBitIndex >>> 6] >>> alignment & (1L << count) - 1L;
            this.randomBitIndex += count;
            return result;
        }
        long result = this.randomBits[this.randomBitIndex >>> 6] >>> alignment & (1L << 64 - alignment) - 1L;
        this.randomBitIndex += count;
        if (this.randomBitIndex >= 512) {
            this.moreRandomBits();
            this.randomBitIndex -= 512;
        }
        alignment = (this.randomBitIndex & 0x3F);
        result <<= alignment;
        result |= (this.randomBits[this.randomBitIndex >>> 6] >>> 64 - alignment & (1L << alignment) - 1L);
        return result;
    }
    
    @NotNull
    @Override
    public RandomSource fork() {
        final WorldgenCryptoRandom fork = new WorldgenCryptoRandom(0, 0, null, 0L);
        System.arraycopy(Globals.WORLD_SEED, 0, fork.worldSeed, 0, 16);
        fork.message[0] = this.message[0];
        fork.message[1] = this.message[1];
        fork.message[2] = this.message[2];
        fork.message[3] = this.message[3];
        fork.randomBitIndex = this.randomBitIndex;
        fork.counter = this.counter;
        fork.nextLong();
        return fork;
    }
    
    @Override
    public int next(final int bits) {
        return (int)this.getBits(bits);
    }
    
    @Override
    public void consumeCount(final int count) {
        this.randomBitIndex += count;
        if (this.randomBitIndex >= 1024) {
            this.randomBitIndex -= 512;
            this.counter += this.randomBitIndex >>> 9;
            this.randomBitIndex &= 0x1FF;
            this.randomBitIndex += 512;
        }
    }
    
    @Override
    public int nextInt(final int bound) {
        final int bits = Mth.ceillog2(bound);
        int result;
        do {
            result = (int)this.getBits(bits);
        } while (result >= bound);
        return result;
    }
    
    @Override
    public long nextLong() {
        return this.getBits(64);
    }
    
    @Override
    public double nextDouble() {
        return this.getBits(53) * 1.1102230246251565E-16;
    }
    
    @Override
    public long setDecorationSeed(final long worldSeed, final int blockX, final int blockZ) {
        this.setSecureSeed(blockX, blockZ, Globals.Salt.POPULATION, 0L);
        return (long)blockX << 32 | ((long)blockZ & 0xFFFFFFFFL);
    }
    
    @Override
    public void setFeatureSeed(final long populationSeed, final int index, final int step) {
        this.setSecureSeed((int)(populationSeed >> 32), (int)populationSeed, Globals.Salt.DECORATION, index + 10000L * step);
    }
    
    @Override
    public void setLargeFeatureSeed(final long worldSeed, final int chunkX, final int chunkZ) {
        super.setLargeFeatureSeed(worldSeed, chunkX, chunkZ);
    }
    
    @Override
    public void setLargeFeatureWithSalt(final long worldSeed, final int regionX, final int regionZ, final int salt) {
        super.setLargeFeatureWithSalt(worldSeed, regionX, regionZ, salt);
    }
    
    public static RandomSource seedSlimeChunk(final int chunkX, final int chunkZ) {
        return new WorldgenCryptoRandom(chunkX, chunkZ, Globals.Salt.SLIME_CHUNK, 0L);
    }
    
    static {
        HASHED_ZERO_SEED = Hashing.hashWorldSeed(new long[16]);
        LAST_SEEN_WORLD_SEED = ThreadLocal.withInitial(() -> new long[16]);
        HASHED_WORLD_SEED = ThreadLocal.withInitial(() -> WorldgenCryptoRandom.HASHED_ZERO_SEED);
    }
}
