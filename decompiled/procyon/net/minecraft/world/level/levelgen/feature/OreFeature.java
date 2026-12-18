// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.function.Function;
import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import java.util.Objects;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import java.util.BitSet;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.Mth;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class OreFeature extends Feature<OreConfiguration>
{
    public OreFeature(final Codec<OreConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<OreConfiguration> context) {
        final RandomSource randomSource = context.random();
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final OreConfiguration oreConfiguration = context.config();
        final float f = randomSource.nextFloat() * 3.1415927f;
        final float f2 = oreConfiguration.size / 8.0f;
        final int ceil = Mth.ceil((oreConfiguration.size / 16.0f * 2.0f + 1.0f) / 2.0f);
        final double d = blockPos.getX() + Math.sin(f) * f2;
        final double d2 = blockPos.getX() - Math.sin(f) * f2;
        final double d3 = blockPos.getZ() + Math.cos(f) * f2;
        final double d4 = blockPos.getZ() - Math.cos(f) * f2;
        final int i = 2;
        final double d5 = blockPos.getY() + randomSource.nextInt(3) - 2;
        final double d6 = blockPos.getY() + randomSource.nextInt(3) - 2;
        final int i2 = blockPos.getX() - Mth.ceil(f2) - ceil;
        final int i3 = blockPos.getY() - 2 - ceil;
        final int i4 = blockPos.getZ() - Mth.ceil(f2) - ceil;
        final int i5 = 2 * (Mth.ceil(f2) + ceil);
        final int i6 = 2 * (2 + ceil);
        for (int i7 = i2; i7 <= i2 + i5; ++i7) {
            for (int i8 = i4; i8 <= i4 + i5; ++i8) {
                if (i3 <= worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, i7, i8)) {
                    return this.doPlace(worldGenLevel, randomSource, oreConfiguration, d, d2, d3, d4, d5, d6, i2, i3, i4, i5, i6);
                }
            }
        }
        return false;
    }
    
    protected boolean doPlace(final WorldGenLevel level, final RandomSource random, final OreConfiguration config, final double minX, final double maxX, final double minZ, final double maxZ, final double minY, final double maxY, final int x, final int y, final int z, final int width, final int height) {
        int i = 0;
        final BitSet bitSet = new BitSet(width * height * width);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final int i2 = config.size;
        final double[] doubles = new double[i2 * 4];
        for (int i3 = 0; i3 < i2; ++i3) {
            final float f = i3 / (float)i2;
            final double d = Mth.lerp(f, minX, maxX);
            final double d2 = Mth.lerp(f, minY, maxY);
            final double d3 = Mth.lerp(f, minZ, maxZ);
            final double d4 = random.nextDouble() * i2 / 16.0;
            final double d5 = ((Mth.sin(3.1415927f * f) + 1.0f) * d4 + 1.0) / 2.0;
            doubles[i3 * 4 + 0] = d;
            doubles[i3 * 4 + 1] = d2;
            doubles[i3 * 4 + 2] = d3;
            doubles[i3 * 4 + 3] = d5;
        }
        for (int i3 = 0; i3 < i2 - 1; ++i3) {
            if (doubles[i3 * 4 + 3] > 0.0) {
                for (int i4 = i3 + 1; i4 < i2; ++i4) {
                    if (doubles[i4 * 4 + 3] > 0.0) {
                        final double d = doubles[i3 * 4 + 0] - doubles[i4 * 4 + 0];
                        final double d2 = doubles[i3 * 4 + 1] - doubles[i4 * 4 + 1];
                        final double d3 = doubles[i3 * 4 + 2] - doubles[i4 * 4 + 2];
                        final double d4 = doubles[i3 * 4 + 3] - doubles[i4 * 4 + 3];
                        if (d4 * d4 > d * d + d2 * d2 + d3 * d3) {
                            if (d4 > 0.0) {
                                doubles[i4 * 4 + 3] = -1.0;
                            }
                            else {
                                doubles[i3 * 4 + 3] = -1.0;
                            }
                        }
                    }
                }
            }
        }
        try (final BulkSectionAccess bulkSectionAccess = new BulkSectionAccess(level)) {
            for (int i3x = 0; i3x < i2; ++i3x) {
                final double d = doubles[i3x * 4 + 3];
                if (d >= 0.0) {
                    final double d2 = doubles[i3x * 4 + 0];
                    final double d3 = doubles[i3x * 4 + 1];
                    final double d4 = doubles[i3x * 4 + 2];
                    final int max = Math.max(Mth.floor(d2 - d), x);
                    final int max2 = Math.max(Mth.floor(d3 - d), y);
                    final int max3 = Math.max(Mth.floor(d4 - d), z);
                    final int max4 = Math.max(Mth.floor(d2 + d), max);
                    final int max5 = Math.max(Mth.floor(d3 + d), max2);
                    final int max6 = Math.max(Mth.floor(d4 + d), max3);
                    for (int i5 = max; i5 <= max4; ++i5) {
                        final double d6 = (i5 + 0.5 - d2) / d;
                        if (d6 * d6 < 1.0) {
                            for (int i6 = max2; i6 <= max5; ++i6) {
                                final double d7 = (i6 + 0.5 - d3) / d;
                                if (d6 * d6 + d7 * d7 < 1.0) {
                                    for (int i7 = max3; i7 <= max6; ++i7) {
                                        final double d8 = (i7 + 0.5 - d4) / d;
                                        if (d6 * d6 + d7 * d7 + d8 * d8 < 1.0 && !level.isOutsideBuildHeight(i6)) {
                                            final int i8 = i5 - x + (i6 - y) * width + (i7 - z) * width * height;
                                            if (!bitSet.get(i8)) {
                                                bitSet.set(i8);
                                                mutableBlockPos.set(i5, i6, i7);
                                                if (level.ensureCanWrite(mutableBlockPos)) {
                                                    final LevelChunkSection section = bulkSectionAccess.getSection(mutableBlockPos);
                                                    if (section != null) {
                                                        final int relativeBlockPosCoord = SectionPos.sectionRelative(i5);
                                                        final int relativeBlockPosCoord2 = SectionPos.sectionRelative(i6);
                                                        final int relativeBlockPosCoord3 = SectionPos.sectionRelative(i7);
                                                        final BlockState blockState = section.getBlockState(relativeBlockPosCoord, relativeBlockPosCoord2, relativeBlockPosCoord3);
                                                        for (final OreConfiguration.TargetBlockState targetBlockState : config.targetStates) {
                                                            final BlockState state = blockState;
                                                            final BulkSectionAccess obj = bulkSectionAccess;
                                                            Objects.requireNonNull(obj);
                                                            if (canPlaceOre(state, obj::getBlockState, random, config, targetBlockState, mutableBlockPos)) {
                                                                section.setBlockState(relativeBlockPosCoord, relativeBlockPosCoord2, relativeBlockPosCoord3, targetBlockState.state, false);
                                                                ++i;
                                                                break;
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return i > 0;
    }
    
    public static boolean canPlaceOre(final BlockState state, final Function<BlockPos, BlockState> adjacentStateAccessor, final RandomSource random, final OreConfiguration config, final OreConfiguration.TargetBlockState targetState, final BlockPos.MutableBlockPos mutablePos) {
        return targetState.target.test(state, random) && (shouldSkipAirCheck(random, config.discardChanceOnAirExposure) || !Feature.isAdjacentToAir(adjacentStateAccessor, mutablePos));
    }
    
    protected static boolean shouldSkipAirCheck(final RandomSource random, final float chance) {
        return chance <= 0.0f || (chance < 1.0f && random.nextFloat() >= chance);
    }
}
