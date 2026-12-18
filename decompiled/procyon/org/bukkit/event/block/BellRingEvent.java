// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.block.BlockFace;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BellRingEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final BlockFace direction;
    private final Entity entity;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BellRingEvent(@NotNull final Block block, @NotNull final BlockFace direction, @Nullable final Entity entity) {
        super(block);
        this.direction = direction;
        this.entity = entity;
    }
    
    @NotNull
    public BlockFace getDirection() {
        return this.direction;
    }
    
    @Nullable
    public Entity getEntity() {
        return this.entity;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BellRingEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BellRingEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
