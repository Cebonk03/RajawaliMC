// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;

public interface BlockInventoryHolder extends InventoryHolder
{
    @NotNull
    Block getBlock();
}
