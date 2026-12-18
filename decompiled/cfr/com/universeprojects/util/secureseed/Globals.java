/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.secureseed;

import com.universeprojects.config.UniverseConfig;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public class Globals {
    public static final int WORLD_SEED_LONGS = 16;
    public static final int WORLD_SEED_BITS = 1024;
    public static final long[] WORLD_SEED = new long[16];
    public static final ThreadLocal<Integer> DIMENSION_THREAD_LOCAL = ThreadLocal.withInitial(() -> 0);
    private static transient /* synthetic */ String nDbzOjDIvk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init(ServerLevel level) {
        if (!UniverseConfig.useSecureSeedLogic) {
            return;
        }
        long[] seed = level.getServer().getWorldData().worldGenOptions().featureSeed();
        System.arraycopy(seed, 0, WORLD_SEED, 0, 16);
        MinecraftServer server = level.getServer();
        ServerLevel[] levelsArray = server.levelsArray;
        ResourceKey<Level> levelDimension = level.dimension();
        int worldIndex = -1;
        int index = 0;
        for (ServerLevel iteratedLevel : levelsArray) {
            if (iteratedLevel != null && iteratedLevel.dimension() == levelDimension) {
                worldIndex = index;
                break;
            }
            ++index;
        }
        if (worldIndex == -1) {
            worldIndex = levelsArray.length;
        }
        DIMENSION_THREAD_LOCAL.set(worldIndex);
    }

    public static long[] createRandomWorldSeed() {
        long[] seed = new long[16];
        SecureRandom random = new SecureRandom();
        for (int itr = 0; itr < 16; ++itr) {
            seed[itr] = random.nextLong();
        }
        return seed;
    }

    public static Optional<long[]> parseSeed(String seedStr) {
        if (seedStr.isEmpty()) {
            return Optional.empty();
        }
        if (seedStr.length() != 1024) {
            throw new IllegalArgumentException("Secure seed length must be 1024-bit but found " + seedStr.length() + "-bit.");
        }
        long[] seed = new long[16];
        for (int itr = 0; itr < 16; ++itr) {
            int start = itr * 64;
            int end = start + 64;
            String seedSection = seedStr.substring(start, end);
            BigInteger seedInDecimal = new BigInteger(seedSection, 2);
            seed[itr] = seedInDecimal.longValue();
        }
        return Optional.of(seed);
    }

    public static String seedToString(long[] seed) {
        StringBuilder seedBuilder = new StringBuilder();
        for (long longV : seed) {
            String binaryStr = String.format("%64s", Long.toBinaryString(longV)).replace(' ', '0');
            seedBuilder.append(binaryStr);
        }
        return seedBuilder.toString();
    }

    public static enum Salt {
        UNDEFINED,
        BASTION_FEATURE,
        WOODLAND_MANSION_FEATURE,
        MINESHAFT_FEATURE,
        BURIED_TREASURE_FEATURE,
        NETHER_FORTRESS_FEATURE,
        PILLAGER_OUTPOST_FEATURE,
        GEODE_FEATURE,
        NETHER_FOSSIL_FEATURE,
        OCEAN_MONUMENT_FEATURE,
        RUINED_PORTAL_FEATURE,
        POTENTIONAL_FEATURE,
        GENERATE_FEATURE,
        JIGSAW_PLACEMENT,
        STRONGHOLDS,
        POPULATION,
        DECORATION,
        SLIME_CHUNK;

    }
}

