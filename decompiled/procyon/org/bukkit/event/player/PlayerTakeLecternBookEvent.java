// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.block.Lectern;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerTakeLecternBookEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Lectern lectern;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerTakeLecternBookEvent(@NotNull final Player player, @NotNull final Lectern lectern) {
        super(player);
        this.lectern = lectern;
    }
    
    @NotNull
    public Lectern getLectern() {
        return this.lectern;
    }
    
    @Nullable
    public ItemStack getBook() {
        return this.lectern.getInventory().getItem(0);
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
        return PlayerTakeLecternBookEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerTakeLecternBookEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
