// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;

public class BlockBreakEvent extends BlockExpEvent implements Cancellable
{
    private final Player player;
    private boolean dropItems;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockBreakEvent(@NotNull final Block block, @NotNull final Player player) {
        super(block, 0);
        this.player = player;
        this.dropItems = true;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
    }
    
    public void setDropItems(final boolean dropItems) {
        this.dropItems = dropItems;
    }
    
    public boolean isDropItems() {
        return this.dropItems;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
}
