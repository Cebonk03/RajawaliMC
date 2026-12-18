// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Bukkit;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerEditBookEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final BookMeta previousBookMeta;
    private final int slot;
    private BookMeta newBookMeta;
    private boolean isSigning;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerEditBookEvent(@NotNull final Player player, final int slot, @NotNull final BookMeta previousBookMeta, @NotNull final BookMeta newBookMeta, final boolean isSigning) {
        super(player);
        this.previousBookMeta = previousBookMeta;
        this.newBookMeta = newBookMeta;
        this.slot = slot;
        this.isSigning = isSigning;
    }
    
    @NotNull
    public BookMeta getPreviousBookMeta() {
        return this.previousBookMeta.clone();
    }
    
    @NotNull
    public BookMeta getNewBookMeta() {
        return this.newBookMeta.clone();
    }
    
    @Deprecated(since = "1.13.1", forRemoval = true)
    public int getSlot() {
        return this.slot;
    }
    
    public void setNewBookMeta(@NotNull final BookMeta newBookMeta) throws IllegalArgumentException {
        Preconditions.checkArgument(newBookMeta != null, (Object)"New book meta must not be null");
        Bukkit.getItemFactory().equals(newBookMeta, null);
        this.newBookMeta = newBookMeta.clone();
    }
    
    public boolean isSigning() {
        return this.isSigning;
    }
    
    public void setSigning(final boolean signing) {
        this.isSigning = signing;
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
        return PlayerEditBookEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerEditBookEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
