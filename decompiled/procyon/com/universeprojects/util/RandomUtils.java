// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.world.level.levelgen.RandomSupport;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.BitRandomSource;
import ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom;

public final class RandomUtils
{
    public static final SimpleThreadUnsafeRandom RANDOM;
    
    private RandomUtils() {
    }
    
    public static long boundedNextLong(final BitRandomSource rng, final long bound) {
        final long m = bound - 1L;
        long r = rng.nextLong();
        if ((bound & m) == 0x0L) {
            r &= m;
        }
        else {
            for (long u = r >>> 1; u + m - (r = u % bound) < 0L; u = rng.nextLong() >>> 1) {}
        }
        return r;
    }
    
    public static int boundedNextInt(final BitRandomSource rng, final int bound) {
        final int m = bound - 1;
        int r = rng.nextInt();
        if ((bound & m) == 0x0) {
            r &= m;
        }
        else {
            for (int u = r >>> 1; u + m - (r = u % bound) < 0; u = rng.nextInt() >>> 1) {}
        }
        return r;
    }
    
    @NotNull
    public static RandomSource getRandom(final PositionalRandomFactory deriver) {
        if (deriver instanceof XoroshiroRandomSource.XoroshiroPositionalRandomFactory) {
            return new XoroshiroRandomSource(0L, 0L);
        }
        if (deriver instanceof LegacyRandomSource.LegacyPositionalRandomFactory) {
            return new SingleThreadedRandomSource(0L);
        }
        throw new IllegalArgumentException();
    }
    
    static {
        RANDOM = new SimpleThreadUnsafeRandom(RandomSupport.generateUniqueSeed());
    }
}
