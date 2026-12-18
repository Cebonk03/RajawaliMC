// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.material;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;

record MaterialRuleList(NoiseChunk.BlockStateFiller[] materialRuleList) implements NoiseChunk.BlockStateFiller {
    @Override
    public BlockState calculate(final DensityFunction.FunctionContext context) {
        for (final NoiseChunk.BlockStateFiller blockStateFiller : this.materialRuleList) {
            final BlockState blockState = blockStateFiller.calculate(context);
            if (blockState != null) {
                return blockState;
            }
        }
        return null;
    }
}
