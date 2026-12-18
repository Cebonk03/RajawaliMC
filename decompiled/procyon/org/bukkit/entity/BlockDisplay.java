// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.BlockData;

public interface BlockDisplay extends Display
{
    @NotNull
    BlockData getBlock();
    
    void setBlock(@NotNull final BlockData p0);
}
