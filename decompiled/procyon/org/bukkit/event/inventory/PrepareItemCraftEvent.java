// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.event.HandlerList;

public class PrepareItemCraftEvent extends InventoryEvent
{
    private static final HandlerList HANDLER_LIST;
    private final boolean repair;
    private final CraftingInventory matrix;
    
    @ApiStatus.Internal
    public PrepareItemCraftEvent(@NotNull final CraftingInventory matrix, @NotNull final InventoryView view, final boolean isRepair) {
        super(view);
        this.matrix = matrix;
        this.repair = isRepair;
    }
    
    @Nullable
    public Recipe getRecipe() {
        return this.matrix.getRecipe();
    }
    
    @NotNull
    @Override
    public CraftingInventory getInventory() {
        return this.matrix;
    }
    
    public boolean isRepair() {
        return this.repair;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PrepareItemCraftEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PrepareItemCraftEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
