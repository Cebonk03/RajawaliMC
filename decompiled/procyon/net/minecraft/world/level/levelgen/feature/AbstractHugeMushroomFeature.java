// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;

public abstract class AbstractHugeMushroomFeature extends Feature<HugeMushroomFeatureConfiguration>
{
    public AbstractHugeMushroomFeature(final Codec<HugeMushroomFeatureConfiguration> codec) {
        super(codec);
    }
    
    protected void placeTrunk(final LevelAccessor level, final RandomSource random, final BlockPos pos, final HugeMushroomFeatureConfiguration config, final int maxHeight, final BlockPos.MutableBlockPos mutablePos) {
        for (int i = 0; i < maxHeight; ++i) {
            mutablePos.set(pos).move(Direction.UP, i);
            this.placeMushroomBlock(level, mutablePos, config.stemProvider.getState(random, pos));
        }
    }
    
    protected void placeMushroomBlock(final LevelAccessor level, final BlockPos.MutableBlockPos mutablePos, final BlockState state) {
        final BlockState blockState = level.getBlockState(mutablePos);
        if (blockState.isAir() || blockState.is(BlockTags.REPLACEABLE_BY_MUSHROOMS)) {
            this.setBlock(level, mutablePos, state);
        }
    }
    
    protected int getTreeHeight(final RandomSource random) {
        int i = random.nextInt(3) + 4;
        if (random.nextInt(12) == 0) {
            i *= 2;
        }
        return i;
    }
    
    protected boolean isValidPosition(final LevelAccessor level, final BlockPos pos, final int maxHeight, final BlockPos.MutableBlockPos mutablePos, final HugeMushroomFeatureConfiguration config) {
        final int y = pos.getY();
        if (y < level.getMinY() + 1 || y + maxHeight + 1 > level.getMaxY()) {
            return false;
        }
        final BlockState blockState = level.getBlockState(pos.below());
        if (!Feature.isDirt(blockState) && !blockState.is(BlockTags.MUSHROOM_GROW_BLOCK)) {
            return false;
        }
        for (int i = 0; i <= maxHeight; ++i) {
            for (int treeRadiusForHeight = this.getTreeRadiusForHeight(-1, -1, config.foliageRadius, i), i2 = -treeRadiusForHeight; i2 <= treeRadiusForHeight; ++i2) {
                for (int i3 = -treeRadiusForHeight; i3 <= treeRadiusForHeight; ++i3) {
                    final BlockState blockState2 = level.getBlockState(mutablePos.setWithOffset(pos, i2, i, i3));
                    if (!blockState2.isAir() && !blockState2.is(BlockTags.LEAVES)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<HugeMushroomFeatureConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        final HugeMushroomFeatureConfiguration hugeMushroomFeatureConfiguration = context.config();
        final int treeHeight = this.getTreeHeight(randomSource);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        if (!this.isValidPosition(worldGenLevel, blockPos, treeHeight, mutableBlockPos, hugeMushroomFeatureConfiguration)) {
            return false;
        }
        this.makeCap(worldGenLevel, randomSource, blockPos, treeHeight, mutableBlockPos, hugeMushroomFeatureConfiguration);
        this.placeTrunk(worldGenLevel, randomSource, blockPos, hugeMushroomFeatureConfiguration, treeHeight, mutableBlockPos);
        return true;
    }
    
    protected abstract int getTreeRadiusForHeight(final int p0, final int p1, final int p2, final int p3);
    
    protected abstract void makeCap(final LevelAccessor p0, final RandomSource p1, final BlockPos p2, final int p3, final BlockPos.MutableBlockPos p4, final HugeMushroomFeatureConfiguration p5);
}
