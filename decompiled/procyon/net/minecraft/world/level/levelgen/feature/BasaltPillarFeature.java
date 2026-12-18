// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class BasaltPillarFeature extends Feature<NoneFeatureConfiguration>
{
    public BasaltPillarFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        if (worldGenLevel.isEmptyBlock(blockPos) && !worldGenLevel.isEmptyBlock(blockPos.above())) {
            final BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
            final BlockPos.MutableBlockPos mutableBlockPos2 = blockPos.mutable();
            boolean flag = true;
            boolean flag2 = true;
            boolean flag3 = true;
            boolean flag4 = true;
            while (worldGenLevel.isEmptyBlock(mutableBlockPos)) {
                if (worldGenLevel.isOutsideBuildHeight(mutableBlockPos)) {
                    return true;
                }
                worldGenLevel.setBlock(mutableBlockPos, Blocks.BASALT.defaultBlockState(), 2);
                flag = (flag && this.placeHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.NORTH)));
                flag2 = (flag2 && this.placeHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.SOUTH)));
                flag3 = (flag3 && this.placeHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.WEST)));
                flag4 = (flag4 && this.placeHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.EAST)));
                mutableBlockPos.move(Direction.DOWN);
            }
            mutableBlockPos.move(Direction.UP);
            this.placeBaseHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.NORTH));
            this.placeBaseHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.SOUTH));
            this.placeBaseHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.WEST));
            this.placeBaseHangOff(worldGenLevel, randomSource, mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.EAST));
            mutableBlockPos.move(Direction.DOWN);
            final BlockPos.MutableBlockPos mutableBlockPos3 = new BlockPos.MutableBlockPos();
            for (int i = -3; i < 4; ++i) {
                for (int i2 = -3; i2 < 4; ++i2) {
                    final int i3 = Mth.abs(i) * Mth.abs(i2);
                    if (randomSource.nextInt(10) < 10 - i3) {
                        mutableBlockPos3.set(mutableBlockPos.offset(i, 0, i2));
                        int i4 = 3;
                        while (worldGenLevel.isEmptyBlock(mutableBlockPos2.setWithOffset(mutableBlockPos3, Direction.DOWN))) {
                            mutableBlockPos3.move(Direction.DOWN);
                            if (--i4 <= 0) {
                                break;
                            }
                        }
                        if (!worldGenLevel.isEmptyBlock(mutableBlockPos2.setWithOffset(mutableBlockPos3, Direction.DOWN))) {
                            worldGenLevel.setBlock(mutableBlockPos3, Blocks.BASALT.defaultBlockState(), 2);
                        }
                    }
                }
            }
            return true;
        }
        return false;
    }
    
    private void placeBaseHangOff(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        if (random.nextBoolean()) {
            level.setBlock(pos, Blocks.BASALT.defaultBlockState(), 2);
        }
    }
    
    private boolean placeHangOff(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        if (random.nextInt(10) != 0) {
            level.setBlock(pos, Blocks.BASALT.defaultBlockState(), 2);
            return true;
        }
        return false;
    }
}
