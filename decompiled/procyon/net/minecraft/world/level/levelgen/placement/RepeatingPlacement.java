// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

public abstract class RepeatingPlacement extends PlacementModifier
{
    protected abstract int count(final RandomSource p0, final BlockPos p1);
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        return IntStream.range(0, this.count(random, pos)).mapToObj(i -> pos);
    }
}
