// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Lectern;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerLecternPageChangeEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Lectern lectern;
    private final ItemStack book;
    private final PageChangeDirection pageChangeDirection;
    private final int oldPage;
    private int newPage;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerLecternPageChangeEvent(final Player player, final Lectern lectern, final ItemStack book, final PageChangeDirection pageChangeDirection, final int oldPage, final int newPage) {
        super(player);
        this.lectern = lectern;
        this.book = book;
        this.pageChangeDirection = pageChangeDirection;
        this.oldPage = oldPage;
        this.newPage = newPage;
    }
    
    public Lectern getLectern() {
        return this.lectern;
    }
    
    public ItemStack getBook() {
        return this.book;
    }
    
    public PageChangeDirection getPageChangeDirection() {
        return this.pageChangeDirection;
    }
    
    public int getOldPage() {
        return this.oldPage;
    }
    
    public int getNewPage() {
        return this.newPage;
    }
    
    public void setNewPage(final int newPage) {
        this.newPage = newPage;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerLecternPageChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerLecternPageChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum PageChangeDirection
    {
        LEFT, 
        RIGHT;
    }
}
