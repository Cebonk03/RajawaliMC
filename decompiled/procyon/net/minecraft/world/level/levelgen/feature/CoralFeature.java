// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public abstract class CoralFeature extends Feature<NoneFeatureConfiguration>
{
    public CoralFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final Optional<Block> optional = BuiltInRegistries.BLOCK.getRandomElementOf(BlockTags.CORAL_BLOCKS, randomSource).map((Function<? super Holder<Block>, ? extends Block>)Holder::value);
        return !optional.isEmpty() && this.placeFeature(worldGenLevel, randomSource, blockPos, optional.get().defaultBlockState());
    }
    
    protected abstract boolean placeFeature(final LevelAccessor p0, final RandomSource p1, final BlockPos p2, final BlockState p3);
    
    protected boolean placeCoralBlock(final LevelAccessor level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = level.getBlockState(pos);
        if ((blockState.is(Blocks.WATER) || blockState.is(BlockTags.CORALS)) && level.getBlockState(blockPos).is(Blocks.WATER)) {
            level.setBlock(pos, state, 3);
            if (random.nextFloat() < 0.25f) {
                BuiltInRegistries.BLOCK.getRandomElementOf(BlockTags.CORALS, random).map((Function<? super Holder<Block>, ?>)Holder::value).ifPresent(block -> level.setBlock(blockPos, block.defaultBlockState(), 2));
            }
            else if (random.nextFloat() < 0.05f) {
                level.setBlock(blockPos, ((StateHolder<O, BlockState>)Blocks.SEA_PICKLE.defaultBlockState()).setValue((Property<Comparable>)SeaPickleBlock.PICKLES, random.nextInt(4) + 1), 2);
            }
            for (final Direction direction : Direction.Plane.HORIZONTAL) {
                if (random.nextFloat() < 0.2f) {
                    final BlockPos blockPos2 = pos.relative(direction);
                    if (!level.getBlockState(blockPos2).is(Blocks.WATER)) {
                        continue;
                    }
                    BuiltInRegistries.BLOCK.getRandomElementOf(BlockTags.WALL_CORALS, random).map((Function<? super Holder<Block>, ?>)Holder::value).ifPresent(block -> {
                        BlockState blockState2 = block.defaultBlockState();
                        if (blockState2.hasProperty(BaseCoralWallFanBlock.FACING)) {
                            blockState2 = ((StateHolder<O, BlockState>)blockState2).setValue(BaseCoralWallFanBlock.FACING, direction);
                        }
                        level.setBlock(blockPos1, blockState2, 2);
                        return;
                    });
                }
            }
            return true;
        }
        return false;
    }
}
