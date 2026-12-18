// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.bukkit.block.BlockState;
import com.google.common.base.Preconditions;
import org.bukkit.block.Lectern;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerInsertLecternBookEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Block block;
    private ItemStack book;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerInsertLecternBookEvent(final Player player, final Block block, final ItemStack book) {
        super(player);
        this.block = block;
        this.book = book;
    }
    
    public Block getBlock() {
        return this.block;
    }
    
    public Lectern getLectern() {
        final BlockState state = this.getBlock().getState();
        Preconditions.checkState(state instanceof Lectern, (Object)"Block state of lectern block is no longer a lectern tile state!");
        return (Lectern)state;
    }
    
    public ItemStack getBook() {
        return this.book.clone();
    }
    
    public void setBook(final ItemStack book) {
        Preconditions.checkArgument(book != null, (Object)"Cannot set book to null");
        this.book = book.clone();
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
        return PlayerInsertLecternBookEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerInsertLecternBookEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
