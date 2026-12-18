// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;

@Deprecated
@Warning
public class PrepareInventoryResultEvent extends InventoryEvent
{
    private static final HandlerList HANDLER_LIST;
    private ItemStack result;
    
    @ApiStatus.Internal
    public PrepareInventoryResultEvent(@NotNull final InventoryView inventory, @Nullable final ItemStack result) {
        super(inventory);
        this.result = result;
    }
    
    @Nullable
    public ItemStack getResult() {
        return this.result;
    }
    
    public void setResult(@Nullable final ItemStack result) {
        this.result = result;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PrepareInventoryResultEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PrepareInventoryResultEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
