// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

public class InventoryCreativeEvent extends InventoryClickEvent
{
    private ItemStack item;
    
    @ApiStatus.Internal
    public InventoryCreativeEvent(@NotNull final InventoryView view, @NotNull final InventoryType.SlotType type, final int slot, @NotNull final ItemStack newItem) {
        super(view, type, slot, ClickType.CREATIVE, InventoryAction.PLACE_ALL);
        this.item = newItem;
    }
    
    @NotNull
    @Override
    public ItemStack getCursor() {
        return this.item;
    }
    
    @Override
    public void setCursor(@NotNull final ItemStack item) {
        this.item = item;
    }
}
