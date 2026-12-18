// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.GameEvent;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockReceiveGameEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final GameEvent event;
    private final Entity entity;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockReceiveGameEvent(@NotNull final GameEvent event, @NotNull final Block block, @Nullable final Entity entity) {
        super(block);
        this.event = event;
        this.entity = entity;
    }
    
    @NotNull
    public GameEvent getEvent() {
        return this.event;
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
        return BlockReceiveGameEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockReceiveGameEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
