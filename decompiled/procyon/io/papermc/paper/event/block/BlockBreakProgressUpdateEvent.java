// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class BlockBreakProgressUpdateEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private final float progress;
    private final Entity entity;
    
    @ApiStatus.Internal
    public BlockBreakProgressUpdateEvent(final Block block, final float progress, final Entity entity) {
        super(block);
        this.progress = progress;
        this.entity = entity;
    }
    
    public float getProgress() {
        return this.progress;
    }
    
    public Entity getEntity() {
        return this.entity;
    }
    
    @Override
    public HandlerList getHandlers() {
        return BlockBreakProgressUpdateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BlockBreakProgressUpdateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
