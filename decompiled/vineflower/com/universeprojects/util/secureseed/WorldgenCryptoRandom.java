package com.universeprojects.util.secureseed;

import java.util.Arrays;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import org.jetbrains.annotations.NotNull;

public class WorldgenCryptoRandom extends WorldgenRandom {
   private static final long[] HASHED_ZERO_SEED = Hashing.hashWorldSeed(new long[16]);
   private static final ThreadLocal<long[]> LAST_SEEN_WORLD_SEED = ThreadLocal.withInitial(() -> new long[16]);
   private static final ThreadLocal<long[]> HASHED_WORLD_SEED = ThreadLocal.withInitial(() -> HASHED_ZERO_SEED);
   private final long[] worldSeed = new long[16];
   private final long[] randomBits = new long[8];
   private int randomBitIndex;
   private static final int MAX_RANDOM_BIT_INDEX = 512;
   private static final int LOG2_MAX_RANDOM_BIT_INDEX = 9;
   private long counter;
   private final long[] message = new long[16];
   private final long[] cachedInternalState = new long[16];

   public WorldgenCryptoRandom(int x, int z, Globals.Salt typeSalt, long salt) {
      super(new LegacyRandomSource(0L));
      if (typeSalt != null) {
         this.setSecureSeed(x, z, typeSalt, salt);
      }
   }

   public void setSecureSeed(int x, int z, Globals.Salt typeSalt, long salt) {
      System.arraycopy(Globals.WORLD_SEED, 0, this.worldSeed, 0, 16);
      this.message[0] = (long)x << 32 | z & 4294967295L;
      this.message[1] = (long)Globals.DIMENSION_THREAD_LOCAL.get().intValue() << 32 | salt & 4294967295L;
      this.message[2] = typeSalt.ordinal();
      this.message[3] = this.counter = 0L;
      this.randomBitIndex = 512;
   }

   private long[] getHashedWorldSeed() {
      if (!Arrays.equals(this.worldSeed, LAST_SEEN_WORLD_SEED.get())) {
         HASHED_WORLD_SEED.set(Hashing.hashWorldSeed(this.worldSeed));
         System.arraycopy(this.worldSeed, 0, LAST_SEEN_WORLD_SEED.get(), 0, 16);
      }

      return HASHED_WORLD_SEED.get();
   }

   private void moreRandomBits() {
      this.message[3] = this.counter++;
      System.arraycopy(this.getHashedWorldSeed(), 0, this.randomBits, 0, 8);
      Hashing.hash(this.message, this.randomBits, this.cachedInternalState, 64L, true);
   }

   private long getBits(int count) {
      if (this.randomBitIndex >= 512) {
         this.moreRandomBits();
         this.randomBitIndex -= 512;
      }

      int alignment = this.randomBitIndex & 63;
      if (this.randomBitIndex >>> 6 == this.randomBitIndex + count >>> 6) {
         long result = this.randomBits[this.randomBitIndex >>> 6] >>> alignment & (1L << count) - 1L;
         this.randomBitIndex += count;
         return result;
      }

      long result = this.randomBits[this.randomBitIndex >>> 6] >>> alignment & (1L << 64 - alignment) - 1L;
      this.randomBitIndex += count;
      if (this.randomBitIndex >= 512) {
         this.moreRandomBits();
         this.randomBitIndex -= 512;
      }

      alignment = this.randomBitIndex & 63;
      result <<= alignment;
      return result | this.randomBits[this.randomBitIndex >>> 6] >>> 64 - alignment & (1L << alignment) - 1L;
   }

   @NotNull
   @Override
   public RandomSource fork() {
      WorldgenCryptoRandom fork = new WorldgenCryptoRandom(0, 0, null, 0L);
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
   public int next(int bits) {
      return (int)this.getBits(bits);
   }

   @Override
   public void consumeCount(int count) {
      this.randomBitIndex += count;
      if (this.randomBitIndex >= 1024) {
         this.randomBitIndex -= 512;
         this.counter = this.counter + (this.randomBitIndex >>> 9);
         this.randomBitIndex &= 511;
         this.randomBitIndex += 512;
      }
   }

   @Override
   public int nextInt(int bound) {
      int bits = Mth.ceillog2(bound);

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
      return this.getBits(53) * 1.110223E-16F;
   }

   @Override
   public long setDecorationSeed(long worldSeed, int blockX, int blockZ) {
      this.setSecureSeed(blockX, blockZ, Globals.Salt.POPULATION, 0L);
      return (long)blockX << 32 | blockZ & 4294967295L;
   }

   @Override
   public void setFeatureSeed(long populationSeed, int index, int step) {
      this.setSecureSeed((int)(populationSeed >> 32), (int)populationSeed, Globals.Salt.DECORATION, index + 10000L * step);
   }

   @Override
   public void setLargeFeatureSeed(long worldSeed, int chunkX, int chunkZ) {
      super.setLargeFeatureSeed(worldSeed, chunkX, chunkZ);
   }

   @Override
   public void setLargeFeatureWithSalt(long worldSeed, int regionX, int regionZ, int salt) {
      super.setLargeFeatureWithSalt(worldSeed, regionX, regionZ, salt);
   }

   public static RandomSource seedSlimeChunk(int chunkX, int chunkZ) {
      return new WorldgenCryptoRandom(chunkX, chunkZ, Globals.Salt.SLIME_CHUNK, 0L);
   }
}
