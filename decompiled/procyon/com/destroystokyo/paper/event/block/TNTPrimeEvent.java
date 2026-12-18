// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;

@Deprecated(forRemoval = true, since = "1.19.4")
public class TNTPrimeEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    @NotNull
    private final PrimeReason reason;
    @Nullable
    private final Entity primerEntity;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public TNTPrimeEvent(@NotNull final Block block, @NotNull final PrimeReason reason, @Nullable final Entity primerEntity) {
        super(block);
        this.reason = reason;
        this.primerEntity = primerEntity;
    }
    
    @NotNull
    public PrimeReason getReason() {
        return this.reason;
    }
    
    @Nullable
    public Entity getPrimerEntity() {
        return this.primerEntity;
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
    
    public enum PrimeReason
    {
        EXPLOSION, 
        FIRE, 
        ITEM, 
        PROJECTILE, 
        REDSTONE;
    }
}
