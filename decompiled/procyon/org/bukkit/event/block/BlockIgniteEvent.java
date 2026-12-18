// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockIgniteEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final IgniteCause cause;
    private final Entity ignitingEntity;
    private final Block ignitingBlock;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockIgniteEvent(@NotNull final Block block, @NotNull final IgniteCause cause, @Nullable final Entity ignitingEntity) {
        this(block, cause, ignitingEntity, null);
    }
    
    @ApiStatus.Internal
    public BlockIgniteEvent(@NotNull final Block block, @NotNull final IgniteCause cause, @NotNull final Block ignitingBlock) {
        this(block, cause, null, ignitingBlock);
    }
    
    @ApiStatus.Internal
    public BlockIgniteEvent(@NotNull final Block block, @NotNull final IgniteCause cause, @Nullable final Entity ignitingEntity, @Nullable final Block ignitingBlock) {
        super(block);
        this.cause = cause;
        this.ignitingEntity = ignitingEntity;
        this.ignitingBlock = ignitingBlock;
    }
    
    @NotNull
    public IgniteCause getCause() {
        return this.cause;
    }
    
    @Nullable
    public Player getPlayer() {
        if (this.ignitingEntity instanceof final Player player) {
            return player;
        }
        return null;
    }
    
    @Nullable
    public Entity getIgnitingEntity() {
        return this.ignitingEntity;
    }
    
    @Nullable
    public Block getIgnitingBlock() {
        return this.ignitingBlock;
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
        return BlockIgniteEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockIgniteEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum IgniteCause
    {
        LAVA, 
        FLINT_AND_STEEL, 
        SPREAD, 
        LIGHTNING, 
        FIREBALL, 
        ENDER_CRYSTAL, 
        EXPLOSION, 
        ARROW;
    }
}
