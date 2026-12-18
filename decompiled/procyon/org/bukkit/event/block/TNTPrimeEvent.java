// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class TNTPrimeEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final PrimeCause igniteCause;
    private final Entity primingEntity;
    private final Block primingBlock;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public TNTPrimeEvent(@NotNull final Block block, @NotNull final PrimeCause igniteCause, @Nullable final Entity primingEntity, @Nullable final Block primingBlock) {
        super(block);
        this.igniteCause = igniteCause;
        this.primingEntity = primingEntity;
        this.primingBlock = primingBlock;
    }
    
    @NotNull
    public PrimeCause getCause() {
        return this.igniteCause;
    }
    
    @Nullable
    public Entity getPrimingEntity() {
        return this.primingEntity;
    }
    
    @Nullable
    public Block getPrimingBlock() {
        return this.primingBlock;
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
        return TNTPrimeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return TNTPrimeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum PrimeCause
    {
        FIRE, 
        REDSTONE, 
        PLAYER, 
        EXPLOSION, 
        PROJECTILE, 
        BLOCK_BREAK, 
        DISPENSER;
    }
}
