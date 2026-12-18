// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

@FunctionalInterface
public interface BlockEntityTicker<T extends BlockEntity>
{
    void tick(final Level p0, final BlockPos p1, final BlockState p2, final T p3);
}
