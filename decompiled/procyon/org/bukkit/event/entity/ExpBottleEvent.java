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
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.event.HandlerList;

public class ExpBottleEvent extends ProjectileHitEvent
{
    private static final HandlerList HANDLER_LIST;
    private int exp;
    private boolean showEffect;
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    @ApiStatus.Internal
    public ExpBottleEvent(@NotNull final ThrownExpBottle bottle, final int exp) {
        this(bottle, null, null, null, exp);
    }
    
    @ApiStatus.Internal
    public ExpBottleEvent(@NotNull final ThrownExpBottle bottle, @Nullable final Entity hitEntity, @Nullable final Block hitBlock, @Nullable final BlockFace hitFace, final int exp) {
        super(bottle, hitEntity, hitBlock, hitFace);
        this.showEffect = true;
        this.exp = exp;
    }
    
    @NotNull
    @Override
    public ThrownExpBottle getEntity() {
        return (ThrownExpBottle)this.entity;
    }
    
    public boolean getShowEffect() {
        return this.showEffect;
    }
    
    public void setShowEffect(final boolean showEffect) {
        this.showEffect = showEffect;
    }
    
    public int getExperience() {
        return this.exp;
    }
    
    public void setExperience(final int exp) {
        this.exp = exp;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ExpBottleEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ExpBottleEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
