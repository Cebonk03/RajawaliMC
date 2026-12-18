// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.SmithingInventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;

public class SmithItemEvent extends InventoryClickEvent
{
    @ApiStatus.Internal
    public SmithItemEvent(@NotNull final InventoryView view, @NotNull final InventoryType.SlotType type, final int slot, @NotNull final ClickType click, @NotNull final InventoryAction action) {
        super(view, type, slot, click, action);
    }
    
    @ApiStatus.Internal
    public SmithItemEvent(@NotNull final InventoryView view, @NotNull final InventoryType.SlotType type, final int slot, @NotNull final ClickType click, @NotNull final InventoryAction action, final int key) {
        super(view, type, slot, click, action, key);
    }
    
    @NotNull
    @Override
    public SmithingInventory getInventory() {
        return (SmithingInventory)super.getInventory();
    }
}
