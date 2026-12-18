// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.secureseed;

import java.math.BigInteger;
import java.util.Optional;
import java.security.SecureRandom;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;

public class Globals
{
    public static final int WORLD_SEED_LONGS = 16;
    public static final int WORLD_SEED_BITS = 1024;
    public static final long[] WORLD_SEED;
    public static final ThreadLocal<Integer> DIMENSION_THREAD_LOCAL;
    
    public static void init(final ServerLevel level) {
        if (!UniverseConfig.useSecureSeedLogic) {
            return;
        }
        final long[] seed = level.getServer().getWorldData().worldGenOptions().featureSeed();
        System.arraycopy(seed, 0, Globals.WORLD_SEED, 0, 16);
        final MinecraftServer server = level.getServer();
        final ServerLevel[] levelsArray = server.levelsArray;
        final ResourceKey<Level> levelDimension = level.dimension();
        int worldIndex = -1;
        int index = 0;
        for (final ServerLevel iteratedLevel : levelsArray) {
            if (iteratedLevel != null && iteratedLevel.dimension() == levelDimension) {
                worldIndex = index;
                break;
            }
            ++index;
        }
        if (worldIndex == -1) {
            worldIndex = levelsArray.length;
        }
        Globals.DIMENSION_THREAD_LOCAL.set(worldIndex);
    }
    
    public static long[] createRandomWorldSeed() {
        final long[] seed = new long[16];
        final SecureRandom random = new SecureRandom();
        for (int itr = 0; itr < 16; ++itr) {
            seed[itr] = random.nextLong();
        }
        return seed;
    }
    
    public static Optional<long[]> parseSeed(final String seedStr) {
        if (seedStr.isEmpty()) {
            return Optional.empty();
        }
        if (seedStr.length() != 1024) {
            throw new IllegalArgumentException("Secure seed length must be 1024-bit but found " + seedStr.length() + "-bit.");
        }
        final long[] seed = new long[16];
        for (int itr = 0; itr < 16; ++itr) {
            final int start = itr * 64;
            final int end = start + 64;
            final String seedSection = seedStr.substring(start, end);
            final BigInteger seedInDecimal = new BigInteger(seedSection, 2);
            seed[itr] = seedInDecimal.longValue();
        }
        return Optional.of(seed);
    }
    
    public static String seedToString(final long[] seed) {
        final StringBuilder seedBuilder = new StringBuilder();
        for (final long longV : seed) {
            final String binaryStr = String.format("%64s", Long.toBinaryString(longV)).replace(' ', '0');
            seedBuilder.append(binaryStr);
        }
        return seedBuilder.toString();
    }
    
    static {
        WORLD_SEED = new long[16];
        DIMENSION_THREAD_LOCAL = ThreadLocal.withInitial(() -> 0);
    }
    
    public enum Salt
    {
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
