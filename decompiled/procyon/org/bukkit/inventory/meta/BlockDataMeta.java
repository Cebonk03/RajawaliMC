// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;

public interface BlockDataMeta extends ItemMeta
{
    boolean hasBlockData();
    
    @NotNull
    BlockData getBlockData(@NotNull final Material p0);
    
    void setBlockData(@NotNull final BlockData p0);
}
