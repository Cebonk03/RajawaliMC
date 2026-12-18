// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Projectile;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class ProjectileHitEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity hitEntity;
    private final Block hitBlock;
    private final BlockFace hitFace;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile) {
        this(projectile, null, null, null);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable final Entity hitEntity) {
        this(projectile, hitEntity, null, null);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable final Block hitBlock) {
        this(projectile, null, hitBlock, null);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable final Entity hitEntity, @Nullable final Block hitBlock) {
        this(projectile, hitEntity, hitBlock, null);
    }
    
    @ApiStatus.Internal
    public ProjectileHitEvent(@NotNull final Projectile projectile, @Nullable final Entity hitEntity, @Nullable final Block hitBlock, @Nullable final BlockFace hitFace) {
        super(projectile);
        this.hitEntity = hitEntity;
        this.hitBlock = hitBlock;
        this.hitFace = hitFace;
    }
    
    @NotNull
    @Override
    public Projectile getEntity() {
        return (Projectile)this.entity;
    }
    
    @Nullable
    public Entity getHitEntity() {
        return this.hitEntity;
    }
    
    @Nullable
    public Block getHitBlock() {
        return this.hitBlock;
    }
    
    @Nullable
    public BlockFace getHitBlockFace() {
        return this.hitFace;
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
        return ProjectileHitEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ProjectileHitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
