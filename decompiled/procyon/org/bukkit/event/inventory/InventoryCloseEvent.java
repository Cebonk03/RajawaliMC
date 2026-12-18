// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import org.bukkit.event.HandlerList;

public class InventoryCloseEvent extends InventoryEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Reason reason;
    
    @ApiStatus.Internal
    public InventoryCloseEvent(@NotNull final InventoryView transaction) {
        this(transaction, Reason.UNKNOWN);
    }
    
    @ApiStatus.Internal
    public InventoryCloseEvent(@NotNull final InventoryView transaction, @NotNull final Reason reason) {
        super(transaction);
        this.reason = reason;
    }
    
    @NotNull
    public final HumanEntity getPlayer() {
        return this.transaction.getPlayer();
    }
    
    @NotNull
    public Reason getReason() {
        return this.reason;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return InventoryCloseEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryCloseEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Reason
    {
        UNKNOWN, 
        @Deprecated(since = "1.21.10")
        TELEPORT, 
        CANT_USE, 
        UNLOADED, 
        OPEN_NEW, 
        PLAYER, 
        DISCONNECT, 
        DEATH, 
        PLUGIN;
    }
}
