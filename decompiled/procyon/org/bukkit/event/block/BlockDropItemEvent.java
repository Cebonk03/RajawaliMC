// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import java.util.List;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockDropItemEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final BlockState blockState;
    private final List<Item> items;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockDropItemEvent(@NotNull final Block block, @NotNull final BlockState blockState, @NotNull final Player player, @NotNull final List<Item> items) {
        super(block);
        this.blockState = blockState;
        this.player = player;
        this.items = items;
    }
    
    @NotNull
    public BlockState getBlockState() {
        return this.blockState;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public List<Item> getItems() {
        return this.items;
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
        return BlockDropItemEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockDropItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
