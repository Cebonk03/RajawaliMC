// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.BlockData;

public interface BlockChangeDelegate
{
    boolean setBlockData(final int p0, final int p1, final int p2, @NotNull final BlockData p3);
    
    @NotNull
    BlockData getBlockData(final int p0, final int p1, final int p2);
    
    int getHeight();
    
    boolean isEmpty(final int p0, final int p1, final int p2);
}
