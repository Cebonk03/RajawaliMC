// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Egg;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class ThrownEggHatchEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final Egg egg;
    private boolean hatching;
    private byte numHatches;
    private EntityType hatchType;
    
    @ApiStatus.Internal
    public ThrownEggHatchEvent(final Egg egg, final boolean hatching, final byte numHatches, final EntityType hatchingType) {
        this.egg = egg;
        this.hatching = hatching;
        this.numHatches = numHatches;
        this.hatchType = hatchingType;
    }
    
    public Egg getEgg() {
        return this.egg;
    }
    
    public boolean isHatching() {
        return this.hatching;
    }
    
    public void setHatching(final boolean hatching) {
        this.hatching = hatching;
    }
    
    public EntityType getHatchingType() {
        return this.hatchType;
    }
    
    public void setHatchingType(final EntityType hatchType) {
        Preconditions.checkArgument(hatchType.isSpawnable(), (Object)"Can't spawn that entity type from an egg!");
        this.hatchType = hatchType;
    }
    
    public byte getNumHatches() {
        return this.numHatches;
    }
    
    public void setNumHatches(final byte numHatches) {
        this.numHatches = numHatches;
    }
    
    @Override
    public HandlerList getHandlers() {
        return ThrownEggHatchEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ThrownEggHatchEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
