// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public interface WorldlyContainerHolder
{
    WorldlyContainer getContainer(final BlockState p0, final LevelAccessor p1, final BlockPos p2);
}
