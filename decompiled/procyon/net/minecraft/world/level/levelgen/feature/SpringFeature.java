// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.SpringConfiguration;

public class SpringFeature extends Feature<SpringConfiguration>
{
    public SpringFeature(final Codec<SpringConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<SpringConfiguration> context) {
        final SpringConfiguration springConfiguration = context.config();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        if (!worldGenLevel.getBlockState(blockPos.above()).is(springConfiguration.validBlocks)) {
            return false;
        }
        if (springConfiguration.requiresBlockBelow && !worldGenLevel.getBlockState(blockPos.below()).is(springConfiguration.validBlocks)) {
            return false;
        }
        final BlockState blockState = worldGenLevel.getBlockState(blockPos);
        if (!blockState.isAir() && !blockState.is(springConfiguration.validBlocks)) {
            return false;
        }
        int i = 0;
        int i2 = 0;
        if (worldGenLevel.getBlockState(blockPos.west()).is(springConfiguration.validBlocks)) {
            ++i2;
        }
        if (worldGenLevel.getBlockState(blockPos.east()).is(springConfiguration.validBlocks)) {
            ++i2;
        }
        if (worldGenLevel.getBlockState(blockPos.north()).is(springConfiguration.validBlocks)) {
            ++i2;
        }
        if (worldGenLevel.getBlockState(blockPos.south()).is(springConfiguration.validBlocks)) {
            ++i2;
        }
        if (worldGenLevel.getBlockState(blockPos.below()).is(springConfiguration.validBlocks)) {
            ++i2;
        }
        int i3 = 0;
        if (worldGenLevel.isEmptyBlock(blockPos.west())) {
            ++i3;
        }
        if (worldGenLevel.isEmptyBlock(blockPos.east())) {
            ++i3;
        }
        if (worldGenLevel.isEmptyBlock(blockPos.north())) {
            ++i3;
        }
        if (worldGenLevel.isEmptyBlock(blockPos.south())) {
            ++i3;
        }
        if (worldGenLevel.isEmptyBlock(blockPos.below())) {
            ++i3;
        }
        if (i2 == springConfiguration.rockCount && i3 == springConfiguration.holeCount) {
            worldGenLevel.setBlock(blockPos, springConfiguration.state.createLegacyBlock(), 2);
            worldGenLevel.scheduleTick(blockPos, springConfiguration.state.getType(), 0);
            ++i;
        }
        return i > 0;
    }
}
