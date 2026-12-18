// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.CraftingRecipe;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class CrafterCraftEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final CraftingRecipe recipe;
    private ItemStack result;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public CrafterCraftEvent(@NotNull final Block crafter, @NotNull final CraftingRecipe recipe, @NotNull final ItemStack result) {
        super(crafter);
        this.result = result;
        this.recipe = recipe;
    }
    
    @NotNull
    public ItemStack getResult() {
        return this.result.clone();
    }
    
    public void setResult(@NotNull final ItemStack result) {
        this.result = result.clone();
    }
    
    @NotNull
    public CraftingRecipe getRecipe() {
        return this.recipe;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return CrafterCraftEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return CrafterCraftEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
