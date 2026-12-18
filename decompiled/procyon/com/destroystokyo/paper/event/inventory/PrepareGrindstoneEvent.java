// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.GrindstoneInventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import org.bukkit.Warning;

@Deprecated(since = "1.16.1")
@Warning
public class PrepareGrindstoneEvent extends PrepareResultEvent
{
    @ApiStatus.Internal
    public PrepareGrindstoneEvent(@NotNull final InventoryView inventory, @Nullable final ItemStack result) {
        super(inventory, result);
    }
    
    @NotNull
    @Override
    public GrindstoneInventory getInventory() {
        return (GrindstoneInventory)super.getInventory();
    }
}
