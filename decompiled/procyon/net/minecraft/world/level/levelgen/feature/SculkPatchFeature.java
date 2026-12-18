// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.world.level.block.SculkBehaviour;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.LevelAccessor;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.SculkPatchConfiguration;

public class SculkPatchFeature extends Feature<SculkPatchConfiguration>
{
    public SculkPatchFeature(final Codec<SculkPatchConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<SculkPatchConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        if (!this.canSpreadFrom(worldGenLevel, blockPos)) {
            return false;
        }
        final SculkPatchConfiguration sculkPatchConfiguration = context.config();
        final RandomSource randomSource = context.random();
        final SculkSpreader sculkSpreader = SculkSpreader.createWorldGenSpreader();
        for (int i = sculkPatchConfiguration.spreadRounds() + sculkPatchConfiguration.growthRounds(), i2 = 0; i2 < i; ++i2) {
            for (int i3 = 0; i3 < sculkPatchConfiguration.chargeCount(); ++i3) {
                sculkSpreader.addCursors(blockPos, sculkPatchConfiguration.amountPerCharge());
            }
            final boolean flag = i2 < sculkPatchConfiguration.spreadRounds();
            for (int i4 = 0; i4 < sculkPatchConfiguration.spreadAttempts(); ++i4) {
                sculkSpreader.updateCursors(worldGenLevel, blockPos, randomSource, flag);
            }
            sculkSpreader.clear();
        }
        final BlockPos blockPos2 = blockPos.below();
        if (randomSource.nextFloat() <= sculkPatchConfiguration.catalystChance() && worldGenLevel.getBlockState(blockPos2).isCollisionShapeFullBlock(worldGenLevel, blockPos2)) {
            worldGenLevel.setBlock(blockPos, Blocks.SCULK_CATALYST.defaultBlockState(), 3);
        }
        for (int i3 = sculkPatchConfiguration.extraRareGrowths().sample(randomSource), i4 = 0; i4 < i3; ++i4) {
            final BlockPos blockPos3 = blockPos.offset(randomSource.nextInt(5) - 2, 0, randomSource.nextInt(5) - 2);
            if (worldGenLevel.getBlockState(blockPos3).isAir() && worldGenLevel.getBlockState(blockPos3.below()).isFaceSturdy(worldGenLevel, blockPos3.below(), Direction.UP)) {
                worldGenLevel.setBlock(blockPos3, ((StateHolder<O, BlockState>)Blocks.SCULK_SHRIEKER.defaultBlockState()).setValue((Property<Comparable>)SculkShriekerBlock.CAN_SUMMON, true), 3);
            }
        }
        return true;
    }
    
    private boolean canSpreadFrom(final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        if (!(blockState.getBlock() instanceof SculkBehaviour)) {
            if (blockState.isAir() || (blockState.is(Blocks.WATER) && blockState.getFluidState().isSource())) {
                final Stream<Direction> stream = Direction.stream();
                Objects.requireNonNull(pos);
                if (stream.map((Function<? super Direction, ?>)pos::relative).anyMatch(blockPos -> level.getBlockState(blockPos).isCollisionShapeFullBlock(level, blockPos))) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
}
