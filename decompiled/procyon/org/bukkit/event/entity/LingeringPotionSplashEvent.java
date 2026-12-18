// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.entity.Projectile;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class LingeringPotionSplashEvent extends ProjectileHitEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final AreaEffectCloud effectCloud;
    private boolean allowEmptyAreaEffectCreation;
    private boolean cancelled;
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    @ApiStatus.Internal
    public LingeringPotionSplashEvent(@NotNull final ThrownPotion potion, @NotNull final AreaEffectCloud effectCloud) {
        this(potion, null, null, null, effectCloud);
    }
    
    @ApiStatus.Internal
    public LingeringPotionSplashEvent(@NotNull final ThrownPotion potion, @Nullable final Entity hitEntity, @Nullable final Block hitBlock, @Nullable final BlockFace hitFace, @NotNull final AreaEffectCloud effectCloud) {
        super(potion, hitEntity, hitBlock, hitFace);
        this.effectCloud = effectCloud;
    }
    
    @NotNull
    @Override
    public ThrownPotion getEntity() {
        return (ThrownPotion)this.entity;
    }
    
    @NotNull
    public AreaEffectCloud getAreaEffectCloud() {
        return this.effectCloud;
    }
    
    public void allowsEmptyCreation(final boolean allowEmptyAreaEffectCreation) {
        this.allowEmptyAreaEffectCreation = allowEmptyAreaEffectCreation;
    }
    
    public boolean allowsEmptyCreation() {
        return this.allowEmptyAreaEffectCreation;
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
        return LingeringPotionSplashEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return LingeringPotionSplashEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
