// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import java.util.function.Function;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.Codec;

public class CaveWorldCarver extends WorldCarver<CaveCarverConfiguration>
{
    public CaveWorldCarver(final Codec<CaveCarverConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean isStartChunk(final CaveCarverConfiguration config, final RandomSource random) {
        return random.nextFloat() <= config.probability;
    }
    
    @Override
    public boolean carve(final CarvingContext context, final CaveCarverConfiguration config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeAccessor, final RandomSource random, final Aquifer aquifer, final ChunkPos chunkPos, final CarvingMask carvingMask) {
        final int blockPosCoord = SectionPos.sectionToBlockCoord(this.getRange() * 2 - 1);
        for (int randomInt = random.nextInt(random.nextInt(random.nextInt(this.getCaveBound()) + 1) + 1), i = 0; i < randomInt; ++i) {
            final double d = chunkPos.getBlockX(random.nextInt(16));
            final double d2 = config.y.sample(random, context);
            final double d3 = chunkPos.getBlockZ(random.nextInt(16));
            final double d4 = config.horizontalRadiusMultiplier.sample(random);
            final double d5 = config.verticalRadiusMultiplier.sample(random);
            final double d6 = config.floorLevel.sample(random);
            final CarveSkipChecker carveSkipChecker = (skipContext, relativeX, relativeY, relativeZ, y) -> shouldSkip(relativeX, relativeY, relativeZ, d5);
            int i2 = 1;
            if (random.nextInt(4) == 0) {
                final double d7 = config.yScale.sample(random);
                final float f = 1.0f + random.nextFloat() * 6.0f;
                this.createRoom(context, config, chunk, biomeAccessor, aquifer, d, d2, d3, f, d7, carvingMask, carveSkipChecker);
                i2 += random.nextInt(4);
            }
            for (int i3 = 0; i3 < i2; ++i3) {
                final float f2 = random.nextFloat() * 6.2831855f;
                final float f = (random.nextFloat() - 0.5f) / 4.0f;
                final float thickness = this.getThickness(random);
                final int i4 = blockPosCoord - random.nextInt(blockPosCoord / 4);
                final int i5 = 0;
                this.createTunnel(context, config, chunk, biomeAccessor, random.nextLong(), aquifer, d, d2, d3, d4, d5, thickness, f2, f, 0, i4, this.getYScale(), carvingMask, carveSkipChecker);
            }
        }
        return true;
    }
    
    protected int getCaveBound() {
        return 15;
    }
    
    protected float getThickness(final RandomSource random) {
        float f = random.nextFloat() * 2.0f + random.nextFloat();
        if (random.nextInt(10) == 0) {
            f *= random.nextFloat() * random.nextFloat() * 3.0f + 1.0f;
        }
        return f;
    }
    
    protected double getYScale() {
        return 1.0;
    }
    
    protected void createRoom(final CarvingContext context, final CaveCarverConfiguration config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeAccessor, final Aquifer aquifer, final double x, final double y, final double z, final float radius, final double horizontalVerticalRatio, final CarvingMask carvingMask, final CarveSkipChecker skipChecker) {
        final double d = 1.5 + Mth.sin(1.5707963705062866) * radius;
        final double d2 = d * horizontalVerticalRatio;
        this.carveEllipsoid(context, config, chunk, biomeAccessor, aquifer, x + 1.0, y, z, d, d2, carvingMask, skipChecker);
    }
    
    protected void createTunnel(final CarvingContext context, final CaveCarverConfiguration config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeAccessor, final long seed, final Aquifer aquifer, double x, double y, double z, final double horizontalRadiusMultiplier, final double verticalRadiusMultiplier, final float thickness, float yaw, float pitch, final int branchIndex, final int branchCount, final double horizontalVerticalRatio, final CarvingMask carvingMask, final CarveSkipChecker skipChecker) {
        final RandomSource randomSource = RandomSource.create(seed);
        final int i = randomSource.nextInt(branchCount / 2) + branchCount / 4;
        final boolean flag = randomSource.nextInt(6) == 0;
        float f = 0.0f;
        float f2 = 0.0f;
        for (int i2 = branchIndex; i2 < branchCount; ++i2) {
            final double d = 1.5 + Mth.sin(3.1415927f * i2 / branchCount) * thickness;
            final double d2 = d * horizontalVerticalRatio;
            final float cos = Mth.cos(pitch);
            x += Mth.cos(yaw) * cos;
            y += Mth.sin(pitch);
            z += Mth.sin(yaw) * cos;
            pitch *= (flag ? 0.92f : 0.7f);
            pitch += f2 * 0.1f;
            yaw += f * 0.1f;
            f2 *= 0.9f;
            f *= 0.75f;
            f2 += (randomSource.nextFloat() - randomSource.nextFloat()) * randomSource.nextFloat() * 2.0f;
            f += (randomSource.nextFloat() - randomSource.nextFloat()) * randomSource.nextFloat() * 4.0f;
            if (i2 == i && thickness > 1.0f) {
                this.createTunnel(context, config, chunk, biomeAccessor, randomSource.nextLong(), aquifer, x, y, z, horizontalRadiusMultiplier, verticalRadiusMultiplier, randomSource.nextFloat() * 0.5f + 0.5f, yaw - 1.5707964f, pitch / 3.0f, i2, branchCount, 1.0, carvingMask, skipChecker);
                this.createTunnel(context, config, chunk, biomeAccessor, randomSource.nextLong(), aquifer, x, y, z, horizontalRadiusMultiplier, verticalRadiusMultiplier, randomSource.nextFloat() * 0.5f + 0.5f, yaw + 1.5707964f, pitch / 3.0f, i2, branchCount, 1.0, carvingMask, skipChecker);
                return;
            }
            if (randomSource.nextInt(4) != 0) {
                if (!WorldCarver.canReach(chunk.getPos(), x, z, i2, branchCount, thickness)) {
                    return;
                }
                this.carveEllipsoid(context, config, chunk, biomeAccessor, aquifer, x, y, z, d * horizontalRadiusMultiplier, d2 * verticalRadiusMultiplier, carvingMask, skipChecker);
            }
        }
    }
    
    private static boolean shouldSkip(final double relative, final double relativeY, final double relativeZ, final double minrelativeY) {
        return relativeY <= minrelativeY || relative * relative + relativeY * relativeY + relativeZ * relativeZ >= 1.0;
    }
}
