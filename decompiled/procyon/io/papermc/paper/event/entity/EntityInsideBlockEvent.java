// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityInsideBlockEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Block block;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityInsideBlockEvent(final Entity entity, final Block block) {
        super(entity);
        this.block = block;
    }
    
    public Block getBlock() {
        return this.block;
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
        return EntityInsideBlockEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityInsideBlockEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
