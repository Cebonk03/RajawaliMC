// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import net.kyori.adventure.text.Component;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class InventoryOpenEvent extends InventoryEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Component titleOverride;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public InventoryOpenEvent(@NotNull final InventoryView transaction) {
        super(transaction);
    }
    
    @NotNull
    public final HumanEntity getPlayer() {
        return this.transaction.getPlayer();
    }
    
    @Nullable
    public Component titleOverride() {
        return this.titleOverride;
    }
    
    public void titleOverride(@Nullable final Component titleOverride) {
        this.titleOverride = titleOverride;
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
        return InventoryOpenEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryOpenEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
