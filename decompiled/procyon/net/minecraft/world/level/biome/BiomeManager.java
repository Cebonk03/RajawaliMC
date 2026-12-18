// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.jpountz.xxhash.XXHashFactory;
import net.minecraft.core.QuartPos;
import net.minecraft.util.LinearCongruentialGenerator;
import net.minecraft.util.Mth;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import com.google.common.hash.Hashing;
import java.nio.ByteBuffer;
import com.universeprojects.config.UniverseConfig;
import net.jpountz.xxhash.XXHash64;

public class BiomeManager
{
    public static final int CHUNK_CENTER_QUART;
    private static final int ZOOM_BITS = 2;
    private static final int ZOOM = 4;
    private static final int ZOOM_MASK = 3;
    private final NoiseBiomeSource noiseBiomeSource;
    private final long biomeZoomSeed;
    private static final XXHash64 XXHASH;
    private static final double MAX_OFFSET = 0.4500000001;
    
    public BiomeManager(final NoiseBiomeSource noiseBiomeSource, final long biomeZoomSeed) {
        this.noiseBiomeSource = noiseBiomeSource;
        this.biomeZoomSeed = biomeZoomSeed;
    }
    
    public static long obfuscateSeed(final long seed) {
        return UniverseConfig.fastBiomeSeedObfuscation ? BiomeManager.XXHASH.hash(ByteBuffer.allocate(8).putLong(0, seed), UniverseConfig.biomeSeedObfuscationKey) : Hashing.sha256().hashLong(seed).asLong();
    }
    
    public BiomeManager withDifferentSource(final NoiseBiomeSource newSource) {
        return new BiomeManager(newSource, this.biomeZoomSeed);
    }
    
    public Holder<Biome> getBiome(final BlockPos pos) {
        final int xMinus2 = pos.getX() - 2;
        final int yMinus2 = pos.getY() - 2;
        final int zMinus2 = pos.getZ() - 2;
        final int x = xMinus2 >> 2;
        final int y = yMinus2 >> 2;
        final int z = zMinus2 >> 2;
        final double quartX = (xMinus2 & 0x3) / 4.0;
        final double quartY = (yMinus2 & 0x3) / 4.0;
        final double quartZ = (zMinus2 & 0x3) / 4.0;
        int smallestX = 0;
        double smallestDist = Double.POSITIVE_INFINITY;
        for (int biomeX = 0; biomeX < 8; ++biomeX) {
            final boolean everyOtherQuad = (biomeX & 0x4) == 0x0;
            final boolean everyOtherPair = (biomeX & 0x2) == 0x0;
            final boolean everyOther = (biomeX & 0x1) == 0x0;
            final double quartXX = everyOtherQuad ? quartX : (quartX - 1.0);
            final double quartYY = everyOtherPair ? quartY : (quartY - 1.0);
            final double quartZZ = everyOther ? quartZ : (quartZ - 1.0);
            double maxQuartYY = 0.0;
            double maxQuartZZ = 0.0;
            if (biomeX != 0) {
                maxQuartYY = Mth.square(Math.max(quartYY + 0.4500000001, Math.abs(quartYY - 0.4500000001)));
                maxQuartZZ = Mth.square(Math.max(quartZZ + 0.4500000001, Math.abs(quartZZ - 0.4500000001)));
                final double maxQuartXX = Mth.square(Math.max(quartXX + 0.4500000001, Math.abs(quartXX - 0.4500000001)));
                if (smallestDist < maxQuartXX + maxQuartYY + maxQuartZZ) {
                    continue;
                }
            }
            final int xx = everyOtherQuad ? x : (x + 1);
            final int yy = everyOtherPair ? y : (y + 1);
            final int zz = everyOther ? z : (z + 1);
            long seed = LinearCongruentialGenerator.next(this.biomeZoomSeed, xx);
            seed = LinearCongruentialGenerator.next(seed, yy);
            seed = LinearCongruentialGenerator.next(seed, zz);
            seed = LinearCongruentialGenerator.next(seed, xx);
            seed = LinearCongruentialGenerator.next(seed, yy);
            seed = LinearCongruentialGenerator.next(seed, zz);
            final double sqrX = Mth.square(quartXX + getFiddle(seed));
            if (biomeX == 0 || smallestDist >= sqrX + maxQuartYY + maxQuartZZ) {
                seed = LinearCongruentialGenerator.next(seed, this.biomeZoomSeed);
                final double sqrY = Mth.square(quartYY + getFiddle(seed));
                if (biomeX == 0 || smallestDist >= sqrX + sqrY + maxQuartZZ) {
                    seed = LinearCongruentialGenerator.next(seed, this.biomeZoomSeed);
                    final double biomeDist = sqrX + sqrY + Mth.square(quartZZ + getFiddle(seed));
                    if (smallestDist > biomeDist) {
                        smallestX = biomeX;
                        smallestDist = biomeDist;
                    }
                }
            }
        }
        return this.noiseBiomeSource.getNoiseBiome(((smallestX & 0x4) == 0x0) ? x : (x + 1), ((smallestX & 0x2) == 0x0) ? y : (y + 1), ((smallestX & 0x1) == 0x0) ? z : (z + 1));
    }
    
    public Holder<Biome> getNoiseBiomeAtPosition(final double x, final double y, final double z) {
        final int quartPosCoord = QuartPos.fromBlock(Mth.floor(x));
        final int quartPosCoord2 = QuartPos.fromBlock(Mth.floor(y));
        final int quartPosCoord3 = QuartPos.fromBlock(Mth.floor(z));
        return this.getNoiseBiomeAtQuart(quartPosCoord, quartPosCoord2, quartPosCoord3);
    }
    
    public Holder<Biome> getNoiseBiomeAtPosition(final BlockPos pos) {
        final int quartPosX = QuartPos.fromBlock(pos.getX());
        final int quartPosY = QuartPos.fromBlock(pos.getY());
        final int quartPosZ = QuartPos.fromBlock(pos.getZ());
        return this.getNoiseBiomeAtQuart(quartPosX, quartPosY, quartPosZ);
    }
    
    public Holder<Biome> getNoiseBiomeAtQuart(final int x, final int y, final int z) {
        return this.noiseBiomeSource.getNoiseBiome(x, y, z);
    }
    
    private static double getFiddledDistance(final long seed, final int x, final int y, final int z, final double xNoise, final double yNoise, final double zNoise) {
        long l = LinearCongruentialGenerator.next(seed, x);
        l = LinearCongruentialGenerator.next(l, y);
        l = LinearCongruentialGenerator.next(l, z);
        l = LinearCongruentialGenerator.next(l, x);
        l = LinearCongruentialGenerator.next(l, y);
        l = LinearCongruentialGenerator.next(l, z);
        final double fiddle = getFiddle(l);
        l = LinearCongruentialGenerator.next(l, seed);
        final double fiddle2 = getFiddle(l);
        l = LinearCongruentialGenerator.next(l, seed);
        final double fiddle3 = getFiddle(l);
        return Mth.square(zNoise + fiddle3) + Mth.square(yNoise + fiddle2) + Mth.square(xNoise + fiddle);
    }
    
    private static double getFiddle(final long seed) {
        return ((seed >> 24 & 0x3FFL) - 512L) * 8.7890625E-4;
    }
    
    static {
        CHUNK_CENTER_QUART = QuartPos.fromBlock(8);
        XXHASH = XXHashFactory.fastestInstance().hash64();
    }
    
    public interface NoiseBiomeSource
    {
        Holder<Biome> getNoiseBiome(final int p0, final int p1, final int p2);
    }
}
