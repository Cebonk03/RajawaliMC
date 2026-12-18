// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.Block;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.levelgen.feature.configurations.ColumnFeatureConfiguration;

public class BasaltColumnsFeature extends Feature<ColumnFeatureConfiguration>
{
    private static final ImmutableList<Block> CANNOT_PLACE_ON;
    private static final int CLUSTERED_REACH = 5;
    private static final int CLUSTERED_SIZE = 50;
    private static final int UNCLUSTERED_REACH = 8;
    private static final int UNCLUSTERED_SIZE = 15;
    
    public BasaltColumnsFeature(final Codec<ColumnFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<ColumnFeatureConfiguration> context) {
        final int seaLevel = context.chunkGenerator().getSeaLevel();
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final ColumnFeatureConfiguration columnFeatureConfiguration = context.config();
        if (!canPlaceAt(worldGenLevel, seaLevel, blockPos.mutable())) {
            return false;
        }
        final int i = columnFeatureConfiguration.height().sample(randomSource);
        final boolean flag = randomSource.nextFloat() < 0.9f;
        final int min = Math.min(i, flag ? 5 : 8);
        final int i2 = flag ? 50 : 15;
        boolean flag2 = false;
        for (final BlockPos blockPos2 : BlockPos.randomBetweenClosed(randomSource, i2, blockPos.getX() - min, blockPos.getY(), blockPos.getZ() - min, blockPos.getX() + min, blockPos.getY(), blockPos.getZ() + min)) {
            final int i3 = i - blockPos2.distManhattan(blockPos);
            if (i3 >= 0) {
                flag2 |= this.placeColumn(worldGenLevel, seaLevel, blockPos2, i3, columnFeatureConfiguration.reach().sample(randomSource));
            }
        }
        return flag2;
    }
    
    private boolean placeColumn(final LevelAccessor level, final int seaLevel, final BlockPos pos, final int distance, final int reach) {
        boolean flag = false;
        for (final BlockPos blockPos : BlockPos.betweenClosed(pos.getX() - reach, pos.getY(), pos.getZ() - reach, pos.getX() + reach, pos.getY(), pos.getZ() + reach)) {
            final int i = blockPos.distManhattan(pos);
            final BlockPos blockPos2 = isAirOrLavaOcean(level, seaLevel, blockPos) ? findSurface(level, seaLevel, blockPos.mutable(), i) : findAir(level, blockPos.mutable(), i);
            if (blockPos2 != null) {
                int i2 = distance - i / 2;
                final BlockPos.MutableBlockPos mutableBlockPos = blockPos2.mutable();
                while (i2 >= 0) {
                    if (isAirOrLavaOcean(level, seaLevel, mutableBlockPos)) {
                        this.setBlock(level, mutableBlockPos, Blocks.BASALT.defaultBlockState());
                        mutableBlockPos.move(Direction.UP);
                        flag = true;
                    }
                    else {
                        if (!level.getBlockState(mutableBlockPos).is(Blocks.BASALT)) {
                            break;
                        }
                        mutableBlockPos.move(Direction.UP);
                    }
                    --i2;
                }
            }
        }
        return flag;
    }
    
    private static BlockPos findSurface(final LevelAccessor level, final int seaLevel, final BlockPos.MutableBlockPos pos, int distance) {
        while (pos.getY() > level.getMinY() + 1 && distance > 0) {
            --distance;
            if (canPlaceAt(level, seaLevel, pos)) {
                return pos;
            }
            pos.move(Direction.DOWN);
        }
        return null;
    }
    
    private static boolean canPlaceAt(final LevelAccessor level, final int seaLevel, final BlockPos.MutableBlockPos pos) {
        if (!isAirOrLavaOcean(level, seaLevel, pos)) {
            return false;
        }
        final BlockState blockState = level.getBlockState(pos.move(Direction.DOWN));
        pos.move(Direction.UP);
        return !blockState.isAir() && !BasaltColumnsFeature.CANNOT_PLACE_ON.contains(blockState.getBlock());
    }
    
    private static BlockPos findAir(final LevelAccessor level, final BlockPos.MutableBlockPos pos, int distance) {
        while (pos.getY() <= level.getMaxY() && distance > 0) {
            --distance;
            final BlockState blockState = level.getBlockState(pos);
            if (BasaltColumnsFeature.CANNOT_PLACE_ON.contains(blockState.getBlock())) {
                return null;
            }
            if (blockState.isAir()) {
                return pos;
            }
            pos.move(Direction.UP);
        }
        return null;
    }
    
    private static boolean isAirOrLavaOcean(final LevelAccessor level, final int seaLevel, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.isAir() || (blockState.is(Blocks.LAVA) && pos.getY() <= seaLevel);
    }
    
    static {
        CANNOT_PLACE_ON = ImmutableList.of(Blocks.LAVA, Blocks.BEDROCK, Blocks.MAGMA_BLOCK, Blocks.SOUL_SAND, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_WART, Blocks.CHEST, Blocks.SPAWNER);
    }
}
