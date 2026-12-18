// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;

public class IcebergFeature extends Feature<BlockStateConfiguration>
{
    public IcebergFeature(final Codec<BlockStateConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<BlockStateConfiguration> context) {
        BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        blockPos = new BlockPos(blockPos.getX(), context.chunkGenerator().getSeaLevel(), blockPos.getZ());
        final RandomSource randomSource = context.random();
        final boolean flag = randomSource.nextDouble() > 0.7;
        final BlockState blockState = context.config().state;
        final double d = randomSource.nextDouble() * 2.0 * 3.141592653589793;
        final int i = 11 - randomSource.nextInt(5);
        final int i2 = 3 + randomSource.nextInt(3);
        final boolean flag2 = randomSource.nextDouble() > 0.7;
        final int i3 = 11;
        int i4 = flag2 ? (randomSource.nextInt(6) + 6) : (randomSource.nextInt(15) + 3);
        if (!flag2 && randomSource.nextDouble() > 0.9) {
            i4 += randomSource.nextInt(19) + 7;
        }
        final int min = Math.min(i4 + randomSource.nextInt(11), 18);
        final int min2 = Math.min(i4 + randomSource.nextInt(7) - randomSource.nextInt(5), 11);
        final int i5 = flag2 ? i : 11;
        for (int i6 = -i5; i6 < i5; ++i6) {
            for (int i7 = -i5; i7 < i5; ++i7) {
                for (int i8 = 0; i8 < i4; ++i8) {
                    final int i9 = flag2 ? this.heightDependentRadiusEllipse(i8, i4, min2) : this.heightDependentRadiusRound(randomSource, i8, i4, min2);
                    if (flag2 || i6 < i9) {
                        this.generateIcebergBlock(worldGenLevel, randomSource, blockPos, i4, i6, i8, i7, i9, i5, flag2, i2, d, flag, blockState);
                    }
                }
            }
        }
        this.smooth(worldGenLevel, blockPos, min2, i4, flag2, i);
        for (int i6 = -i5; i6 < i5; ++i6) {
            for (int i7 = -i5; i7 < i5; ++i7) {
                for (int i7x = -1; i7x > -min; --i7x) {
                    final int i9 = flag2 ? Mth.ceil(i5 * (1.0f - (float)Math.pow(i7x, 2.0) / (min * 8.0f))) : i5;
                    final int i10 = this.heightDependentRadiusSteep(randomSource, -i7x, min, min2);
                    if (i6 < i10) {
                        this.generateIcebergBlock(worldGenLevel, randomSource, blockPos, min, i6, i7x, i7, i10, i9, flag2, i2, d, flag, blockState);
                    }
                }
            }
        }
        final boolean flag3 = flag2 ? (randomSource.nextDouble() > 0.1) : (randomSource.nextDouble() > 0.7);
        if (flag3) {
            this.generateCutOut(randomSource, worldGenLevel, min2, i4, blockPos, flag2, i, d, i2);
        }
        return true;
    }
    
    private void generateCutOut(final RandomSource random, final LevelAccessor level, final int majorAxis, final int height, final BlockPos pos, final boolean elliptical, final int ellipseRadius, final double angle, final int minorAxis) {
        final int i = random.nextBoolean() ? -1 : 1;
        final int i2 = random.nextBoolean() ? -1 : 1;
        int randomInt = random.nextInt(Math.max(majorAxis / 2 - 2, 1));
        if (random.nextBoolean()) {
            randomInt = majorAxis / 2 + 1 - random.nextInt(Math.max(majorAxis - majorAxis / 2 - 1, 1));
        }
        int randomInt2 = random.nextInt(Math.max(majorAxis / 2 - 2, 1));
        if (random.nextBoolean()) {
            randomInt2 = majorAxis / 2 + 1 - random.nextInt(Math.max(majorAxis - majorAxis / 2 - 1, 1));
        }
        if (elliptical) {
            randomInt2 = (randomInt = random.nextInt(Math.max(ellipseRadius - 5, 1)));
        }
        final BlockPos blockPos = new BlockPos(i * randomInt, 0, i2 * randomInt2);
        final double d = elliptical ? (angle + 1.5707963267948966) : (random.nextDouble() * 2.0 * 3.141592653589793);
        for (int i3 = 0; i3 < height - 3; ++i3) {
            final int i4 = this.heightDependentRadiusRound(random, i3, height, majorAxis);
            this.carve(i4, i3, pos, level, false, d, blockPos, ellipseRadius, minorAxis);
        }
        for (int i3 = -1; i3 > -height + random.nextInt(5); --i3) {
            final int i4 = this.heightDependentRadiusSteep(random, -i3, height, majorAxis);
            this.carve(i4, i3, pos, level, true, d, blockPos, ellipseRadius, minorAxis);
        }
    }
    
    private void carve(final int radius, final int localY, final BlockPos pos, final LevelAccessor level, final boolean placeWater, final double perpendicularAngle, final BlockPos ellipseOrigin, final int majorRadius, final int minorRadius) {
        final int i = radius + 1 + majorRadius / 3;
        final int i2 = Math.min(radius - 3, 3) + minorRadius / 2 - 1;
        for (int i3 = -i; i3 < i; ++i3) {
            for (int i4 = -i; i4 < i; ++i4) {
                final double d = this.signedDistanceEllipse(i3, i4, ellipseOrigin, i, i2, perpendicularAngle);
                if (d < 0.0) {
                    final BlockPos blockPos = pos.offset(i3, localY, i4);
                    final BlockState blockState = level.getBlockState(blockPos);
                    if (isIcebergState(blockState) || blockState.is(Blocks.SNOW_BLOCK)) {
                        if (placeWater) {
                            this.setBlock(level, blockPos, Blocks.WATER.defaultBlockState());
                        }
                        else {
                            this.setBlock(level, blockPos, Blocks.AIR.defaultBlockState());
                            this.removeFloatingSnowLayer(level, blockPos);
                        }
                    }
                }
            }
        }
    }
    
    private void removeFloatingSnowLayer(final LevelAccessor level, final BlockPos pos) {
        if (level.getBlockState(pos.above()).is(Blocks.SNOW)) {
            this.setBlock(level, pos.above(), Blocks.AIR.defaultBlockState());
        }
    }
    
    private void generateIcebergBlock(final LevelAccessor level, final RandomSource random, final BlockPos pos, final int height, final int localX, final int localY, final int localZ, final int radius, final int majorRadius, final boolean elliptical, final int minorRadius, final double angle, final boolean placeSnow, final BlockState state) {
        final double d = elliptical ? this.signedDistanceEllipse(localX, localZ, BlockPos.ZERO, majorRadius, this.getEllipseC(localY, height, minorRadius), angle) : this.signedDistanceCircle(localX, localZ, BlockPos.ZERO, radius, random);
        if (d < 0.0) {
            final BlockPos blockPos = pos.offset(localX, localY, localZ);
            final double d2 = elliptical ? -0.5 : (-6 - random.nextInt(3));
            if (d > d2 && random.nextDouble() > 0.9) {
                return;
            }
            this.setIcebergBlock(blockPos, level, random, height - localY, height, elliptical, placeSnow, state);
        }
    }
    
    private void setIcebergBlock(final BlockPos pos, final LevelAccessor level, final RandomSource random, final int heightRemaining, final int height, final boolean elliptical, final boolean placeSnow, final BlockState state) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.isAir() || blockState.is(Blocks.SNOW_BLOCK) || blockState.is(Blocks.ICE) || blockState.is(Blocks.WATER)) {
            final boolean flag = !elliptical || random.nextDouble() > 0.05;
            final int i = elliptical ? 3 : 2;
            if (placeSnow && !blockState.is(Blocks.WATER) && heightRemaining <= random.nextInt(Math.max(1, height / i)) + height * 0.6 && flag) {
                this.setBlock(level, pos, Blocks.SNOW_BLOCK.defaultBlockState());
            }
            else {
                this.setBlock(level, pos, state);
            }
        }
    }
    
    private int getEllipseC(final int y, final int height, final int minorAxis) {
        int i = minorAxis;
        if (y > 0 && height - y <= 3) {
            i = minorAxis - (4 - (height - y));
        }
        return i;
    }
    
    private double signedDistanceCircle(final int x, final int z, final BlockPos center, final int radius, final RandomSource random) {
        final float f = 10.0f * Mth.clamp(random.nextFloat(), 0.2f, 0.8f) / radius;
        return f + Math.pow(x - center.getX(), 2.0) + Math.pow(z - center.getZ(), 2.0) - Math.pow(radius, 2.0);
    }
    
    private double signedDistanceEllipse(final int x, final int z, final BlockPos center, final int majorRadius, final int minorRadius, final double angle) {
        return Math.pow(((x - center.getX()) * Math.cos(angle) - (z - center.getZ()) * Math.sin(angle)) / majorRadius, 2.0) + Math.pow(((x - center.getX()) * Math.sin(angle) + (z - center.getZ()) * Math.cos(angle)) / minorRadius, 2.0) - 1.0;
    }
    
    private int heightDependentRadiusRound(final RandomSource random, final int y, final int height, final int majorAxis) {
        final float f = 3.5f - random.nextFloat();
        float f2 = (1.0f - (float)Math.pow(y, 2.0) / (height * f)) * majorAxis;
        if (height > 15 + random.nextInt(5)) {
            final int i = (y < 3 + random.nextInt(6)) ? (y / 2) : y;
            f2 = (1.0f - i / (height * f * 0.4f)) * majorAxis;
        }
        return Mth.ceil(f2 / 2.0f);
    }
    
    private int heightDependentRadiusEllipse(final int y, final int height, final int maxRadius) {
        final float f = 1.0f;
        final float f2 = (1.0f - (float)Math.pow(y, 2.0) / (height * 1.0f)) * maxRadius;
        return Mth.ceil(f2 / 2.0f);
    }
    
    private int heightDependentRadiusSteep(final RandomSource random, final int y, final int height, final int maxRadius) {
        final float f = 1.0f + random.nextFloat() / 2.0f;
        final float f2 = (1.0f - y / (height * f)) * maxRadius;
        return Mth.ceil(f2 / 2.0f);
    }
    
    private static boolean isIcebergState(final BlockState state) {
        return state.is(Blocks.PACKED_ICE) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.BLUE_ICE);
    }
    
    private boolean belowIsAir(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos.below()).isAir();
    }
    
    private void smooth(final LevelAccessor level, final BlockPos pos, final int majorRadius, final int height, final boolean elliptical, final int minorRadius) {
        for (int i = elliptical ? minorRadius : (majorRadius / 2), i2 = -i; i2 <= i; ++i2) {
            for (int i3 = -i; i3 <= i; ++i3) {
                for (int i4 = 0; i4 <= height; ++i4) {
                    final BlockPos blockPos = pos.offset(i2, i4, i3);
                    final BlockState blockState = level.getBlockState(blockPos);
                    if (isIcebergState(blockState) || blockState.is(Blocks.SNOW)) {
                        if (this.belowIsAir(level, blockPos)) {
                            this.setBlock(level, blockPos, Blocks.AIR.defaultBlockState());
                            this.setBlock(level, blockPos.above(), Blocks.AIR.defaultBlockState());
                        }
                        else if (isIcebergState(blockState)) {
                            final BlockState[] blockStates = { level.getBlockState(blockPos.west()), level.getBlockState(blockPos.east()), level.getBlockState(blockPos.north()), level.getBlockState(blockPos.south()) };
                            int i5 = 0;
                            for (final BlockState blockState2 : blockStates) {
                                if (!isIcebergState(blockState2)) {
                                    ++i5;
                                }
                            }
                            if (i5 >= 3) {
                                this.setBlock(level, blockPos, Blocks.AIR.defaultBlockState());
                            }
                        }
                    }
                }
            }
        }
    }
}
