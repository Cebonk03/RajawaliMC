// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.CraftingInventory;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.Recipe;

public class CraftItemEvent extends InventoryClickEvent
{
    private final Recipe recipe;
    
    @ApiStatus.Internal
    public CraftItemEvent(@NotNull final Recipe recipe, @NotNull final InventoryView view, @NotNull final InventoryType.SlotType type, final int slot, @NotNull final ClickType click, @NotNull final InventoryAction action) {
        super(view, type, slot, click, action);
        this.recipe = recipe;
    }
    
    @ApiStatus.Internal
    public CraftItemEvent(@NotNull final Recipe recipe, @NotNull final InventoryView view, @NotNull final InventoryType.SlotType type, final int slot, @NotNull final ClickType click, @NotNull final InventoryAction action, final int key) {
        super(view, type, slot, click, action, key);
        this.recipe = recipe;
    }
    
    @NotNull
    @Override
    public CraftingInventory getInventory() {
        return (CraftingInventory)super.getInventory();
    }
    
    @NotNull
    public Recipe getRecipe() {
        return this.recipe;
    }
}
