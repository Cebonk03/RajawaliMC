// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockFertilizeEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final List<BlockState> blocks;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockFertilizeEvent(@NotNull final Block block, @Nullable final Player player, @NotNull final List<BlockState> blocks) {
        super(block);
        this.player = player;
        this.blocks = blocks;
    }
    
    @Nullable
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public List<BlockState> getBlocks() {
        return this.blocks;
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
        return BlockFertilizeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockFertilizeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
