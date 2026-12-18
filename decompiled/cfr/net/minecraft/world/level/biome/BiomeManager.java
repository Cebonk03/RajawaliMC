/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.biome;

import com.google.common.hash.Hashing;
import com.universeprojects.config.UniverseConfig;
import java.nio.ByteBuffer;
import net.jpountz.xxhash.XXHash64;
import net.jpountz.xxhash.XXHashFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.LinearCongruentialGenerator;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;

public class BiomeManager {
    public static final int CHUNK_CENTER_QUART = QuartPos.fromBlock(8);
    private static final int ZOOM_BITS = 2;
    private static final int ZOOM = 4;
    private static final int ZOOM_MASK = 3;
    private final NoiseBiomeSource noiseBiomeSource;
    private final long biomeZoomSeed;
    private static final XXHash64 XXHASH = XXHashFactory.fastestInstance().hash64();
    private static final double MAX_OFFSET = 0.4500000001;
    private static transient /* synthetic */ String AVojjwRLUo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BiomeManager(NoiseBiomeSource noiseBiomeSource, long biomeZoomSeed) {
        this.noiseBiomeSource = noiseBiomeSource;
        this.biomeZoomSeed = biomeZoomSeed;
    }

    public static long obfuscateSeed(long seed) {
        return UniverseConfig.fastBiomeSeedObfuscation ? XXHASH.hash(ByteBuffer.allocate(8).putLong(0, seed), UniverseConfig.biomeSeedObfuscationKey) : Hashing.sha256().hashLong(seed).asLong();
    }

    public BiomeManager withDifferentSource(NoiseBiomeSource newSource) {
        return new BiomeManager(newSource, this.biomeZoomSeed);
    }

    public Holder<Biome> getBiome(BlockPos pos) {
        int xMinus2 = pos.getX() - 2;
        int yMinus2 = pos.getY() - 2;
        int zMinus2 = pos.getZ() - 2;
        int x = xMinus2 >> 2;
        int y = yMinus2 >> 2;
        int z = zMinus2 >> 2;
        double quartX = (double)(xMinus2 & 3) / 4.0;
        double quartY = (double)(yMinus2 & 3) / 4.0;
        double quartZ = (double)(zMinus2 & 3) / 4.0;
        int smallestX = 0;
        double smallestDist = Double.POSITIVE_INFINITY;
        for (int biomeX = 0; biomeX < 8; ++biomeX) {
            double biomeDist;
            boolean everyOtherQuad = (biomeX & 4) == 0;
            boolean everyOtherPair = (biomeX & 2) == 0;
            boolean everyOther = (biomeX & 1) == 0;
            double quartXX = everyOtherQuad ? quartX : quartX - 1.0;
            double quartYY = everyOtherPair ? quartY : quartY - 1.0;
            double quartZZ = everyOther ? quartZ : quartZ - 1.0;
            double maxQuartYY = 0.0;
            double maxQuartZZ = 0.0;
            if (biomeX != 0) {
                maxQuartYY = Mth.square(Math.max(quartYY + 0.4500000001, Math.abs(quartYY - 0.4500000001)));
                maxQuartZZ = Mth.square(Math.max(quartZZ + 0.4500000001, Math.abs(quartZZ - 0.4500000001)));
                double maxQuartXX = Mth.square(Math.max(quartXX + 0.4500000001, Math.abs(quartXX - 0.4500000001)));
                if (smallestDist < maxQuartXX + maxQuartYY + maxQuartZZ) continue;
            }
            int xx = everyOtherQuad ? x : x + 1;
            int yy = everyOtherPair ? y : y + 1;
            int zz = everyOther ? z : z + 1;
            long seed = LinearCongruentialGenerator.next(this.biomeZoomSeed, xx);
            seed = LinearCongruentialGenerator.next(seed, yy);
            seed = LinearCongruentialGenerator.next(seed, zz);
            seed = LinearCongruentialGenerator.next(seed, xx);
            seed = LinearCongruentialGenerator.next(seed, yy);
            seed = LinearCongruentialGenerator.next(seed, zz);
            double sqrX = Mth.square(quartXX + BiomeManager.getFiddle(seed));
            if (biomeX != 0 && smallestDist < sqrX + maxQuartYY + maxQuartZZ) continue;
            seed = LinearCongruentialGenerator.next(seed, this.biomeZoomSeed);
            double sqrY = Mth.square(quartYY + BiomeManager.getFiddle(seed));
            if (biomeX != 0 && smallestDist < sqrX + sqrY + maxQuartZZ || !(smallestDist > (biomeDist = sqrX + sqrY + Mth.square(quartZZ + BiomeManager.getFiddle(seed = LinearCongruentialGenerator.next(seed, this.biomeZoomSeed)))))) continue;
            smallestX = biomeX;
            smallestDist = biomeDist;
        }
        return this.noiseBiomeSource.getNoiseBiome((smallestX & 4) == 0 ? x : x + 1, (smallestX & 2) == 0 ? y : y + 1, (smallestX & 1) == 0 ? z : z + 1);
    }

    public Holder<Biome> getNoiseBiomeAtPosition(double x, double y, double z) {
        int quartPosCoord = QuartPos.fromBlock(Mth.floor(x));
        int quartPosCoord1 = QuartPos.fromBlock(Mth.floor(y));
        int quartPosCoord2 = QuartPos.fromBlock(Mth.floor(z));
        return this.getNoiseBiomeAtQuart(quartPosCoord, quartPosCoord1, quartPosCoord2);
    }

    public Holder<Biome> getNoiseBiomeAtPosition(BlockPos pos) {
        int quartPosX = QuartPos.fromBlock(pos.getX());
        int quartPosY = QuartPos.fromBlock(pos.getY());
        int quartPosZ = QuartPos.fromBlock(pos.getZ());
        return this.getNoiseBiomeAtQuart(quartPosX, quartPosY, quartPosZ);
    }

    public Holder<Biome> getNoiseBiomeAtQuart(int x, int y, int z) {
        return this.noiseBiomeSource.getNoiseBiome(x, y, z);
    }

    private static double getFiddledDistance(long seed, int x, int y, int z, double xNoise, double yNoise, double zNoise) {
        long l = LinearCongruentialGenerator.next(seed, x);
        l = LinearCongruentialGenerator.next(l, y);
        l = LinearCongruentialGenerator.next(l, z);
        l = LinearCongruentialGenerator.next(l, x);
        l = LinearCongruentialGenerator.next(l, y);
        l = LinearCongruentialGenerator.next(l, z);
        double fiddle = BiomeManager.getFiddle(l);
        l = LinearCongruentialGenerator.next(l, seed);
        double fiddle1 = BiomeManager.getFiddle(l);
        l = LinearCongruentialGenerator.next(l, seed);
        double fiddle2 = BiomeManager.getFiddle(l);
        return Mth.square(zNoise + fiddle2) + Mth.square(yNoise + fiddle1) + Mth.square(xNoise + fiddle);
    }

    private static double getFiddle(long seed) {
        return (double)((seed >> 24 & 0x3FFL) - 512L) * 8.7890625E-4;
    }

    public static interface NoiseBiomeSource {
        public Holder<Biome> getNoiseBiome(int var1, int var2, int var3);
    }
}

