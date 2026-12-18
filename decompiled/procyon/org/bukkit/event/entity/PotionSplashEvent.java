// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import com.google.common.base.Preconditions;
import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.entity.Projectile;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.LivingEntity;
import java.util.Map;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PotionSplashEvent extends ProjectileHitEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    protected final Map<LivingEntity, Double> affectedEntities;
    private boolean cancelled;
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    @ApiStatus.Internal
    public PotionSplashEvent(@NotNull final ThrownPotion potion, @NotNull final Map<LivingEntity, Double> affectedEntities) {
        this(potion, null, null, null, affectedEntities);
    }
    
    @ApiStatus.Internal
    public PotionSplashEvent(@NotNull final ThrownPotion potion, @Nullable final Entity hitEntity, @Nullable final Block hitBlock, @Nullable final BlockFace hitFace, @NotNull final Map<LivingEntity, Double> affectedEntities) {
        super(potion, hitEntity, hitBlock, hitFace);
        this.affectedEntities = affectedEntities;
    }
    
    @NotNull
    @Override
    public ThrownPotion getEntity() {
        return (ThrownPotion)this.entity;
    }
    
    @NotNull
    public ThrownPotion getPotion() {
        return this.getEntity();
    }
    
    @NotNull
    public Collection<LivingEntity> getAffectedEntities() {
        return new ArrayList<LivingEntity>(this.affectedEntities.keySet());
    }
    
    public double getIntensity(@NotNull final LivingEntity entity) {
        final Double intensity = this.affectedEntities.get(entity);
        return (intensity != null) ? intensity : 0.0;
    }
    
    public void setIntensity(@NotNull final LivingEntity entity, final double intensity) {
        Preconditions.checkArgument(entity != null, (Object)"You must specify a valid entity.");
        if (intensity <= 0.0) {
            this.affectedEntities.remove(entity);
        }
        else {
            this.affectedEntities.put(entity, Math.min(intensity, 1.0));
        }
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
        return PotionSplashEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PotionSplashEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
