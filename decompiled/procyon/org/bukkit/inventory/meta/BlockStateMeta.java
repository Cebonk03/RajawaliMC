// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockState;

public interface BlockStateMeta extends ItemMeta
{
    boolean hasBlockState();
    
    void clearBlockState();
    
    @NotNull
    BlockState getBlockState();
    
    void setBlockState(@NotNull final BlockState p0);
}
