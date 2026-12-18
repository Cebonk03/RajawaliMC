// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityPotionEffectEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final PotionEffect oldEffect;
    private final PotionEffect newEffect;
    private final Cause cause;
    private final Action action;
    private boolean override;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityPotionEffectEvent(@NotNull final LivingEntity livingEntity, @Nullable final PotionEffect oldEffect, @Nullable final PotionEffect newEffect, @NotNull final Cause cause, @NotNull final Action action, final boolean override) {
        super(livingEntity);
        this.oldEffect = oldEffect;
        this.newEffect = newEffect;
        this.cause = cause;
        this.action = action;
        this.override = override;
    }
    
    @Nullable
    public PotionEffect getOldEffect() {
        return this.oldEffect;
    }
    
    @Nullable
    public PotionEffect getNewEffect() {
        return this.newEffect;
    }
    
    @NotNull
    public Cause getCause() {
        return this.cause;
    }
    
    @NotNull
    public Action getAction() {
        return this.action;
    }
    
    @NotNull
    public PotionEffectType getModifiedType() {
        return (this.oldEffect == null) ? ((this.newEffect == null) ? null : this.newEffect.getType()) : this.oldEffect.getType();
    }
    
    public boolean isOverride() {
        return this.override;
    }
    
    public void setOverride(final boolean override) {
        this.override = override;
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
        return EntityPotionEffectEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityPotionEffectEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Action
    {
        ADDED, 
        CHANGED, 
        CLEARED, 
        REMOVED;
    }
    
    public enum Cause
    {
        AREA_EFFECT_CLOUD, 
        ARROW, 
        ATTACK, 
        AXOLOTL, 
        BEACON, 
        COMMAND, 
        CONDUIT, 
        CONVERSION, 
        DEATH, 
        DOLPHIN, 
        EXPIRATION, 
        FOOD, 
        ILLUSION, 
        MILK, 
        NAUTILUS, 
        @Deprecated(since = "1.21", forRemoval = true)
        PATROL_CAPTAIN, 
        PLUGIN, 
        POTION_DRINK, 
        POTION_SPLASH, 
        SPIDER_SPAWN, 
        TOTEM, 
        TURTLE_HELMET, 
        UNKNOWN, 
        VILLAGER_TRADE, 
        WARDEN, 
        WITHER_ROSE;
    }
}
