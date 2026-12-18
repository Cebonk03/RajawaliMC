// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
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

public class CanyonWorldCarver extends WorldCarver<CanyonCarverConfiguration>
{
    public CanyonWorldCarver(final Codec<CanyonCarverConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean isStartChunk(final CanyonCarverConfiguration config, final RandomSource random) {
        return random.nextFloat() <= config.probability;
    }
    
    @Override
    public boolean carve(final CarvingContext context, final CanyonCarverConfiguration config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeAccessor, final RandomSource random, final Aquifer aquifer, final ChunkPos chunkPos, final CarvingMask carvingMask) {
        final int i = (this.getRange() * 2 - 1) * 16;
        final double d = chunkPos.getBlockX(random.nextInt(16));
        final int i2 = config.y.sample(random, context);
        final double d2 = chunkPos.getBlockZ(random.nextInt(16));
        final float f = random.nextFloat() * 6.2831855f;
        final float f2 = config.verticalRotation.sample(random);
        final double d3 = config.yScale.sample(random);
        final float f3 = config.shape.thickness.sample(random);
        final int i3 = (int)(i * config.shape.distanceFactor.sample(random));
        final int i4 = 0;
        this.doCarve(context, config, chunk, biomeAccessor, random.nextLong(), aquifer, d, i2, d2, f3, f, f2, 0, i3, d3, carvingMask);
        return true;
    }
    
    private void doCarve(final CarvingContext context, final CanyonCarverConfiguration config, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeAccessor, final long seed, final Aquifer aquifer, double x, double y, double z, final float thickness, float yaw, float pitch, final int branchIndex, final int branchCount, final double horizontalVerticalRatio, final CarvingMask carvingMask) {
        final RandomSource randomSource = RandomSource.create(seed);
        final float[] floats = this.initWidthFactors(context, config, randomSource);
        float f = 0.0f;
        float f2 = 0.0f;
        for (int i = branchIndex; i < branchCount; ++i) {
            double d = 1.5 + Mth.sin(i * 3.1415927f / branchCount) * thickness;
            double d2 = d * horizontalVerticalRatio;
            d *= config.shape.horizontalRadiusFactor.sample(randomSource);
            d2 = this.updateVerticalRadius(config, randomSource, d2, (float)branchCount, (float)i);
            final float cos = Mth.cos(pitch);
            final float sin = Mth.sin(pitch);
            x += Mth.cos(yaw) * cos;
            y += sin;
            z += Mth.sin(yaw) * cos;
            pitch *= 0.7f;
            pitch += f2 * 0.05f;
            yaw += f * 0.05f;
            f2 *= 0.8f;
            f *= 0.5f;
            f2 += (randomSource.nextFloat() - randomSource.nextFloat()) * randomSource.nextFloat() * 2.0f;
            f += (randomSource.nextFloat() - randomSource.nextFloat()) * randomSource.nextFloat() * 4.0f;
            if (randomSource.nextInt(4) != 0) {
                if (!WorldCarver.canReach(chunk.getPos(), x, z, i, branchCount, thickness)) {
                    return;
                }
                this.carveEllipsoid(context, config, chunk, biomeAccessor, aquifer, x, y, z, d, d2, carvingMask, (skipContext, relativeX, relativeY, relativeZ, skipY) -> this.shouldSkip(skipContext, floats, relativeX, relativeY, relativeZ, skipY));
            }
        }
    }
    
    private float[] initWidthFactors(final CarvingContext context, final CanyonCarverConfiguration config, final RandomSource random) {
        final int genDepth = context.getGenDepth();
        final float[] floats = new float[genDepth];
        float f = 1.0f;
        for (int i = 0; i < genDepth; ++i) {
            if (i == 0 || random.nextInt(config.shape.widthSmoothness) == 0) {
                f = 1.0f + random.nextFloat() * random.nextFloat();
            }
            floats[i] = f * f;
        }
        return floats;
    }
    
    private double updateVerticalRadius(final CanyonCarverConfiguration config, final RandomSource random, final double verticalRadius, final float branchCount, final float currentBranch) {
        final float f = 1.0f - Mth.abs(0.5f - currentBranch / branchCount) * 2.0f;
        final float f2 = config.shape.verticalRadiusDefaultFactor + config.shape.verticalRadiusCenterFactor * f;
        return f2 * verticalRadius * Mth.randomBetween(random, 0.75f, 1.0f);
    }
    
    private boolean shouldSkip(final CarvingContext context, final float[] widthFactors, final double relativeX, final double relativeY, final double relativeZ, final int y) {
        final int i = y - context.getMinGenY();
        return (relativeX * relativeX + relativeZ * relativeZ) * widthFactors[i - 1] + relativeY * relativeY / 6.0 >= 1.0;
    }
}
