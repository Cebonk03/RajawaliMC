/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import ca.spottedleaf.moonrise.common.util.SimpleThreadUnsafeRandom;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.BitRandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import org.jetbrains.annotations.NotNull;

public final class RandomUtils {
    public static final SimpleThreadUnsafeRandom RANDOM = new SimpleThreadUnsafeRandom(RandomSupport.generateUniqueSeed());
    private static transient /* synthetic */ String CpbJKOeime = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RandomUtils() {
    }

    public static long boundedNextLong(BitRandomSource rng, long bound) {
        long m = bound - 1L;
        long r = rng.nextLong();
        if ((bound & m) == 0L) {
            r &= m;
        } else {
            long u = r >>> 1;
            while (u + m - (r = u % bound) < 0L) {
                u = rng.nextLong() >>> 1;
            }
        }
        return r;
    }

    public static int boundedNextInt(BitRandomSource rng, int bound) {
        int m = bound - 1;
        int r = rng.nextInt();
        if ((bound & m) == 0) {
            r &= m;
        } else {
            int u = r >>> 1;
            while (u + m - (r = u % bound) < 0) {
                u = rng.nextInt() >>> 1;
            }
        }
        return r;
    }

    @NotNull
    public static RandomSource getRandom(PositionalRandomFactory deriver) {
        if (deriver instanceof XoroshiroRandomSource.XoroshiroPositionalRandomFactory) {
            return new XoroshiroRandomSource(0L, 0L);
        }
        if (deriver instanceof LegacyRandomSource.LegacyPositionalRandomFactory) {
            return new SingleThreadedRandomSource(0L);
        }
        throw new IllegalArgumentException();
    }
}

