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

public class HugeBrownMushroomFeature extends AbstractHugeMushroomFeature
{
    public HugeBrownMushroomFeature(final Codec<HugeMushroomFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    protected void makeCap(final LevelAccessor level, final RandomSource random, final BlockPos pos, final int treeHeight, final BlockPos.MutableBlockPos mutablePos, final HugeMushroomFeatureConfiguration config) {
        for (int i = config.foliageRadius, i2 = -i; i2 <= i; ++i2) {
            for (int i3 = -i; i3 <= i; ++i3) {
                final boolean flag = i2 == -i;
                final boolean flag2 = i2 == i;
                final boolean flag3 = i3 == -i;
                final boolean flag4 = i3 == i;
                final boolean flag5 = flag || flag2;
                final boolean flag6 = flag3 || flag4;
                if (!flag5 || !flag6) {
                    mutablePos.setWithOffset(pos, i2, treeHeight, i3);
                    final boolean flag7 = flag || (flag6 && i2 == 1 - i);
                    final boolean flag8 = flag2 || (flag6 && i2 == i - 1);
                    final boolean flag9 = flag3 || (flag5 && i3 == 1 - i);
                    final boolean flag10 = flag4 || (flag5 && i3 == i - 1);
                    BlockState state = config.capProvider.getState(random, pos);
                    if (state.hasProperty(HugeMushroomBlock.WEST) && state.hasProperty(HugeMushroomBlock.EAST) && state.hasProperty(HugeMushroomBlock.NORTH) && state.hasProperty(HugeMushroomBlock.SOUTH)) {
                        state = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)HugeMushroomBlock.WEST, flag7)).setValue((Property<Comparable>)HugeMushroomBlock.EAST, flag8)).setValue((Property<Comparable>)HugeMushroomBlock.NORTH, flag9)).setValue((Property<Comparable>)HugeMushroomBlock.SOUTH, flag10);
                    }
                    this.placeMushroomBlock(level, mutablePos, state);
                }
            }
        }
    }
    
    @Override
    protected int getTreeRadiusForHeight(final int unused, final int height, final int foliageRadius, final int y) {
        return (y <= 3) ? 0 : foliageRadius;
    }
}
