// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.BlockPileConfiguration;

public class BlockPileFeature extends Feature<BlockPileConfiguration>
{
    public BlockPileFeature(final Codec<BlockPileConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<BlockPileConfiguration> context) {
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final BlockPileConfiguration blockPileConfiguration = context.config();
        if (blockPos.getY() < worldGenLevel.getMinY() + 5) {
            return false;
        }
        final int i = 2 + randomSource.nextInt(2);
        final int i2 = 2 + randomSource.nextInt(2);
        for (final BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-i, 0, -i2), blockPos.offset(i, 1, i2))) {
            final int i3 = blockPos.getX() - blockPos2.getX();
            final int i4 = blockPos.getZ() - blockPos2.getZ();
            if (i3 * i3 + i4 * i4 <= randomSource.nextFloat() * 10.0f - randomSource.nextFloat() * 6.0f) {
                this.tryPlaceBlock(worldGenLevel, blockPos2, randomSource, blockPileConfiguration);
            }
            else {
                if (randomSource.nextFloat() >= 0.031) {
                    continue;
                }
                this.tryPlaceBlock(worldGenLevel, blockPos2, randomSource, blockPileConfiguration);
            }
        }
        return true;
    }
    
    private boolean mayPlaceOn(final LevelAccessor level, final BlockPos pos, final RandomSource random) {
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.is(Blocks.DIRT_PATH) ? random.nextBoolean() : blockState.isFaceSturdy(level, blockPos, Direction.UP);
    }
    
    private void tryPlaceBlock(final LevelAccessor level, final BlockPos pos, final RandomSource random, final BlockPileConfiguration config) {
        if (level.isEmptyBlock(pos) && this.mayPlaceOn(level, pos, random)) {
            level.setBlock(pos, config.stateProvider.getState(random, pos), 260);
        }
    }
}
