// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.util.Mth;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class WeepingVinesFeature extends Feature<NoneFeatureConfiguration>
{
    private static final Direction[] DIRECTIONS;
    
    public WeepingVinesFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final RandomSource randomSource = context.random();
        if (!worldGenLevel.isEmptyBlock(blockPos)) {
            return false;
        }
        final BlockState blockState = worldGenLevel.getBlockState(blockPos.above());
        if (!blockState.is(Blocks.NETHERRACK) && !blockState.is(Blocks.NETHER_WART_BLOCK)) {
            return false;
        }
        this.placeRoofNetherWart(worldGenLevel, randomSource, blockPos);
        this.placeRoofWeepingVines(worldGenLevel, randomSource, blockPos);
        return true;
    }
    
    private void placeRoofNetherWart(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        level.setBlock(pos, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 200; ++i) {
            mutableBlockPos.setWithOffset(pos, random.nextInt(6) - random.nextInt(6), random.nextInt(2) - random.nextInt(5), random.nextInt(6) - random.nextInt(6));
            if (level.isEmptyBlock(mutableBlockPos)) {
                int i2 = 0;
                for (final Direction direction : WeepingVinesFeature.DIRECTIONS) {
                    final BlockState blockState = level.getBlockState(mutableBlockPos2.setWithOffset(mutableBlockPos, direction));
                    if (blockState.is(Blocks.NETHERRACK) || blockState.is(Blocks.NETHER_WART_BLOCK)) {
                        ++i2;
                    }
                    if (i2 > 1) {
                        break;
                    }
                }
                if (i2 == 1) {
                    level.setBlock(mutableBlockPos, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2);
                }
            }
        }
    }
    
    private void placeRoofWeepingVines(final LevelAccessor level, final RandomSource random, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 100; ++i) {
            mutableBlockPos.setWithOffset(pos, random.nextInt(8) - random.nextInt(8), random.nextInt(2) - random.nextInt(7), random.nextInt(8) - random.nextInt(8));
            if (level.isEmptyBlock(mutableBlockPos)) {
                final BlockState blockState = level.getBlockState(mutableBlockPos.above());
                if (blockState.is(Blocks.NETHERRACK) || blockState.is(Blocks.NETHER_WART_BLOCK)) {
                    int randomInt = Mth.nextInt(random, 1, 8);
                    if (random.nextInt(6) == 0) {
                        randomInt *= 2;
                    }
                    if (random.nextInt(5) == 0) {
                        randomInt = 1;
                    }
                    final int i2 = 17;
                    final int i3 = 25;
                    placeWeepingVinesColumn(level, random, mutableBlockPos, randomInt, 17, 25);
                }
            }
        }
    }
    
    public static void placeWeepingVinesColumn(final LevelAccessor level, final RandomSource random, final BlockPos.MutableBlockPos pos, final int height, final int minAge, final int maxAge) {
        for (int i = 0; i <= height; ++i) {
            if (level.isEmptyBlock(pos)) {
                if (i == height || !level.isEmptyBlock(pos.below())) {
                    level.setBlock(pos, ((StateHolder<O, BlockState>)Blocks.WEEPING_VINES.defaultBlockState()).setValue((Property<Comparable>)GrowingPlantHeadBlock.AGE, Mth.nextInt(random, minAge, maxAge)), 2);
                    break;
                }
                level.setBlock(pos, Blocks.WEEPING_VINES_PLANT.defaultBlockState(), 2);
            }
            pos.move(Direction.DOWN);
        }
    }
    
    static {
        DIRECTIONS = Direction.VALUES;
    }
}
