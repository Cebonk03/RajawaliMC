// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.block.DecoratedPot;
import org.jetbrains.annotations.Nullable;

public interface DecoratedPotInventory extends Inventory
{
    void setItem(@Nullable final ItemStack p0);
    
    @Nullable
    ItemStack getItem();
    
    @Nullable
    DecoratedPot getHolder();
}
