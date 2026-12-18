// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.AnvilInventory;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.view.AnvilView;
import com.destroystokyo.paper.event.inventory.PrepareResultEvent;

public class PrepareAnvilEvent extends PrepareResultEvent
{
    @ApiStatus.Internal
    public PrepareAnvilEvent(@NotNull final AnvilView inventory, @Nullable final ItemStack result) {
        super(inventory, result);
    }
    
    @NotNull
    @Override
    public AnvilInventory getInventory() {
        return (AnvilInventory)super.getInventory();
    }
    
    @Override
    public void setResult(@Nullable final ItemStack result) {
        super.setResult(result);
    }
    
    @NotNull
    @Override
    public AnvilView getView() {
        return (AnvilView)super.getView();
    }
}
