// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;

public class DeltaFeature extends Feature<DeltaFeatureConfiguration>
{
    private static final ImmutableList<Block> CANNOT_REPLACE;
    private static final Direction[] DIRECTIONS;
    private static final double RIM_SPAWN_CHANCE = 0.9;
    
    public DeltaFeature(final Codec<DeltaFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<DeltaFeatureConfiguration> context) {
        boolean flag = false;
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final DeltaFeatureConfiguration deltaFeatureConfiguration = context.config();
        final BlockPos blockPos = context.origin();
        final boolean flag2 = randomSource.nextDouble() < 0.9;
        final int i = flag2 ? deltaFeatureConfiguration.rimSize().sample(randomSource) : 0;
        final int i2 = flag2 ? deltaFeatureConfiguration.rimSize().sample(randomSource) : 0;
        final boolean flag3 = flag2 && i != 0 && i2 != 0;
        final int i3 = deltaFeatureConfiguration.size().sample(randomSource);
        final int i4 = deltaFeatureConfiguration.size().sample(randomSource);
        final int max = Math.max(i3, i4);
        for (final BlockPos blockPos2 : BlockPos.withinManhattan(blockPos, i3, 0, i4)) {
            if (blockPos2.distManhattan(blockPos) > max) {
                break;
            }
            if (!isClear(worldGenLevel, blockPos2, deltaFeatureConfiguration)) {
                continue;
            }
            if (flag3) {
                flag = true;
                this.setBlock(worldGenLevel, blockPos2, deltaFeatureConfiguration.rim());
            }
            final BlockPos blockPos3 = blockPos2.offset(i, 0, i2);
            if (!isClear(worldGenLevel, blockPos3, deltaFeatureConfiguration)) {
                continue;
            }
            flag = true;
            this.setBlock(worldGenLevel, blockPos3, deltaFeatureConfiguration.contents());
        }
        return flag;
    }
    
    private static boolean isClear(final LevelAccessor level, final BlockPos pos, final DeltaFeatureConfiguration config) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.is(config.contents().getBlock())) {
            return false;
        }
        if (DeltaFeature.CANNOT_REPLACE.contains(blockState.getBlock())) {
            return false;
        }
        for (final Direction direction : DeltaFeature.DIRECTIONS) {
            final boolean isAir = level.getBlockState(pos.relative(direction)).isAir();
            if ((isAir && direction != Direction.UP) || (!isAir && direction == Direction.UP)) {
                return false;
            }
        }
        return true;
    }
    
    static {
        CANNOT_REPLACE = ImmutableList.of(Blocks.BEDROCK, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_WART, Blocks.CHEST, Blocks.SPAWNER);
        DIRECTIONS = Direction.VALUES;
    }
}
