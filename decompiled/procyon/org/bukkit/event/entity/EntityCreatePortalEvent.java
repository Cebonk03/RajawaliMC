// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.PortalType;
import org.bukkit.block.BlockState;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

@Deprecated(since = "1.14.1")
public class EntityCreatePortalEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final List<BlockState> blocks;
    private final PortalType type;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityCreatePortalEvent(@NotNull final LivingEntity livingEntity, @NotNull final List<BlockState> blocks, @NotNull final PortalType type) {
        super(livingEntity);
        this.blocks = blocks;
        this.type = type;
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    @NotNull
    public List<BlockState> getBlocks() {
        return this.blocks;
    }
    
    @NotNull
    public PortalType getPortalType() {
        return this.type;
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
        return EntityCreatePortalEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityCreatePortalEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
