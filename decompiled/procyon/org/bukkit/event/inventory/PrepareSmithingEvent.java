// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.SmithingInventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import com.destroystokyo.paper.event.inventory.PrepareResultEvent;

public class PrepareSmithingEvent extends PrepareResultEvent
{
    @ApiStatus.Internal
    public PrepareSmithingEvent(@NotNull final InventoryView inventory, @Nullable final ItemStack result) {
        super(inventory, result);
    }
    
    @NotNull
    @Override
    public SmithingInventory getInventory() {
        return (SmithingInventory)super.getInventory();
    }
}
