// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.configurations.HugeMushroomFeatureConfiguration;
import com.mojang.serialization.Codec;

public class HugeRedMushroomFeature extends AbstractHugeMushroomFeature
{
    public HugeRedMushroomFeature(final Codec<HugeMushroomFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    protected void makeCap(final LevelAccessor level, final RandomSource random, final BlockPos pos, final int treeHeight, final BlockPos.MutableBlockPos mutablePos, final HugeMushroomFeatureConfiguration config) {
        for (int i = treeHeight - 3; i <= treeHeight; ++i) {
            final int i2 = (i < treeHeight) ? config.foliageRadius : (config.foliageRadius - 1);
            final int i3 = config.foliageRadius - 2;
            for (int i4 = -i2; i4 <= i2; ++i4) {
                for (int i5 = -i2; i5 <= i2; ++i5) {
                    final boolean flag = i4 == -i2;
                    final boolean flag2 = i4 == i2;
                    final boolean flag3 = i5 == -i2;
                    final boolean flag4 = i5 == i2;
                    final boolean flag5 = flag || flag2;
                    final boolean flag6 = flag3 || flag4;
                    if (i >= treeHeight || flag5 != flag6) {
                        mutablePos.setWithOffset(pos, i4, i, i5);
                        BlockState state = config.capProvider.getState(random, pos);
                        if (state.hasProperty(HugeMushroomBlock.WEST) && state.hasProperty(HugeMushroomBlock.EAST) && state.hasProperty(HugeMushroomBlock.NORTH) && state.hasProperty(HugeMushroomBlock.SOUTH) && state.hasProperty(HugeMushroomBlock.UP)) {
                            state = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)HugeMushroomBlock.UP, i >= treeHeight - 1)).setValue((Property<Comparable>)HugeMushroomBlock.WEST, i4 < -i3)).setValue((Property<Comparable>)HugeMushroomBlock.EAST, i4 > i3)).setValue((Property<Comparable>)HugeMushroomBlock.NORTH, i5 < -i3)).setValue((Property<Comparable>)HugeMushroomBlock.SOUTH, i5 > i3);
                        }
                        this.placeMushroomBlock(level, mutablePos, state);
                    }
                }
            }
        }
    }
    
    @Override
    protected int getTreeRadiusForHeight(final int unused, final int height, final int foliageRadius, final int y) {
        int i = 0;
        if (y < height && y >= height - 3) {
            i = foliageRadius;
        }
        else if (y == height) {
            i = foliageRadius;
        }
        return i;
    }
}
