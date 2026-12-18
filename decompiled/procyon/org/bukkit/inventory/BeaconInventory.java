// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;

public interface BeaconInventory extends Inventory
{
    void setItem(@Nullable final ItemStack p0);
    
    @Nullable
    ItemStack getItem();
}
