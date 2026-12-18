// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

public abstract class PlacementFilter extends PlacementModifier
{
    @Override
    public final Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        return this.shouldPlace(context, random, pos) ? Stream.of(pos) : Stream.of(new BlockPos[0]);
    }
    
    protected abstract boolean shouldPlace(final PlacementContext p0, final RandomSource p1, final BlockPos p2);
}
