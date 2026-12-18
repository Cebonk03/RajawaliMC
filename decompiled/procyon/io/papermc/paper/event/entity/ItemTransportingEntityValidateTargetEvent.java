// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class ItemTransportingEntityValidateTargetEvent extends EntityEvent
{
    protected static final HandlerList HANDLER_LIST;
    private final Block block;
    private boolean allowed;
    
    @ApiStatus.Internal
    public ItemTransportingEntityValidateTargetEvent(final Entity entity, final Block block) {
        super(entity);
        this.allowed = true;
        this.block = block;
    }
    
    public void setAllowed(final boolean allowed) {
        this.allowed = allowed;
    }
    
    public boolean isAllowed() {
        return this.allowed;
    }
    
    public Block getBlock() {
        return this.block;
    }
    
    public static HandlerList getHandlerList() {
        return ItemTransportingEntityValidateTargetEvent.HANDLER_LIST;
    }
    
    @Override
    public HandlerList getHandlers() {
        return ItemTransportingEntityValidateTargetEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
