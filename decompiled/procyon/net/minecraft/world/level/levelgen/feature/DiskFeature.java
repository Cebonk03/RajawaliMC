// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import java.util.function.BiPredicate;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.DiskConfiguration;

public class DiskFeature extends Feature<DiskConfiguration>
{
    public DiskFeature(final Codec<DiskConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<DiskConfiguration> context) {
        final DiskConfiguration diskConfiguration = context.config();
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final RandomSource randomSource = context.random();
        boolean flag = false;
        final int y = blockPos.getY();
        final int i = y + diskConfiguration.halfHeight();
        final int i2 = y - diskConfiguration.halfHeight() - 1;
        final int i3 = diskConfiguration.radius().sample(randomSource);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-i3, 0, -i3), blockPos.offset(i3, 0, i3))) {
            final int i4 = blockPos2.getX() - blockPos.getX();
            final int i5 = blockPos2.getZ() - blockPos.getZ();
            if (i4 * i4 + i5 * i5 <= i3 * i3) {
                flag |= this.placeColumn(diskConfiguration, worldGenLevel, randomSource, i, i2, mutableBlockPos.set(blockPos2));
            }
        }
        return flag;
    }
    
    protected boolean placeColumn(final DiskConfiguration config, final WorldGenLevel level, final RandomSource random, final int maxY, final int minY, final BlockPos.MutableBlockPos pos) {
        boolean flag = false;
        boolean flag2 = false;
        for (int i = maxY; i > minY; --i) {
            pos.setY(i);
            if (((BiPredicate<WorldGenLevel, BlockPos.MutableBlockPos>)config.target()).test(level, pos)) {
                final BlockState state = config.stateProvider().getState(level, random, pos);
                level.setBlock(pos, state, 2);
                if (!flag2) {
                    this.markAboveForPostProcessing(level, pos);
                }
                flag = true;
                flag2 = true;
            }
            else {
                flag2 = false;
            }
        }
        return flag;
    }
}
