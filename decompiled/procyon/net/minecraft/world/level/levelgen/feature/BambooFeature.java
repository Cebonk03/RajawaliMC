// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;

public class BambooFeature extends Feature<ProbabilityFeatureConfiguration>
{
    private static final BlockState BAMBOO_TRUNK;
    private static final BlockState BAMBOO_FINAL_LARGE;
    private static final BlockState BAMBOO_TOP_LARGE;
    private static final BlockState BAMBOO_TOP_SMALL;
    
    public BambooFeature(final Codec<ProbabilityFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<ProbabilityFeatureConfiguration> context) {
        int i = 0;
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        final ProbabilityFeatureConfiguration probabilityFeatureConfiguration = context.config();
        final BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        final BlockPos.MutableBlockPos mutableBlockPos2 = blockPos.mutable();
        if (worldGenLevel.isEmptyBlock(mutableBlockPos)) {
            if (Blocks.BAMBOO.defaultBlockState().canSurvive(worldGenLevel, mutableBlockPos)) {
                final int i2 = randomSource.nextInt(12) + 5;
                if (randomSource.nextFloat() < probabilityFeatureConfiguration.probability) {
                    for (int i3 = randomSource.nextInt(4) + 1, i4 = blockPos.getX() - i3; i4 <= blockPos.getX() + i3; ++i4) {
                        for (int i5 = blockPos.getZ() - i3; i5 <= blockPos.getZ() + i3; ++i5) {
                            final int i6 = i4 - blockPos.getX();
                            final int i7 = i5 - blockPos.getZ();
                            if (i6 * i6 + i7 * i7 <= i3 * i3) {
                                mutableBlockPos2.set(i4, worldGenLevel.getHeight(Heightmap.Types.WORLD_SURFACE, i4, i5) - 1, i5);
                                if (Feature.isDirt(worldGenLevel.getBlockState(mutableBlockPos2))) {
                                    worldGenLevel.setBlock(mutableBlockPos2, Blocks.PODZOL.defaultBlockState(), 2);
                                }
                            }
                        }
                    }
                }
                for (int i3 = 0; i3 < i2 && worldGenLevel.isEmptyBlock(mutableBlockPos); ++i3) {
                    worldGenLevel.setBlock(mutableBlockPos, BambooFeature.BAMBOO_TRUNK, 2);
                    mutableBlockPos.move(Direction.UP, 1);
                }
                if (mutableBlockPos.getY() - blockPos.getY() >= 3) {
                    worldGenLevel.setBlock(mutableBlockPos, BambooFeature.BAMBOO_FINAL_LARGE, 2);
                    worldGenLevel.setBlock(mutableBlockPos.move(Direction.DOWN, 1), BambooFeature.BAMBOO_TOP_LARGE, 2);
                    worldGenLevel.setBlock(mutableBlockPos.move(Direction.DOWN, 1), BambooFeature.BAMBOO_TOP_SMALL, 2);
                }
            }
            ++i;
        }
        return i > 0;
    }
    
    static {
        BAMBOO_TRUNK = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.BAMBOO.defaultBlockState()).setValue((Property<Comparable>)BambooStalkBlock.AGE, 1)).setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE)).setValue((Property<Comparable>)BambooStalkBlock.STAGE, 0);
        BAMBOO_FINAL_LARGE = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)BambooFeature.BAMBOO_TRUNK).setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE)).setValue((Property<Comparable>)BambooStalkBlock.STAGE, 1);
        BAMBOO_TOP_LARGE = ((StateHolder<O, BlockState>)BambooFeature.BAMBOO_TRUNK).setValue(BambooStalkBlock.LEAVES, BambooLeaves.LARGE);
        BAMBOO_TOP_SMALL = ((StateHolder<O, BlockState>)BambooFeature.BAMBOO_TRUNK).setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL);
    }
}
