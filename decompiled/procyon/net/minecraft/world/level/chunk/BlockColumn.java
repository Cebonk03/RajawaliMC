// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.world.level.block.state.BlockState;

public interface BlockColumn
{
    BlockState getBlock(final int p0);
    
    void setBlock(final int p0, final BlockState p1);
}
