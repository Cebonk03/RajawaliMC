// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Egg;
import org.bukkit.event.HandlerList;

public class PlayerEggThrowEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Egg egg;
    private boolean hatching;
    private EntityType hatchType;
    private byte numHatches;
    
    @ApiStatus.Internal
    public PlayerEggThrowEvent(@NotNull final Player player, @NotNull final Egg egg, final boolean hatching, final byte numHatches, @NotNull final EntityType hatchingType) {
        super(player);
        this.egg = egg;
        this.hatching = hatching;
        this.numHatches = numHatches;
        this.hatchType = hatchingType;
    }
    
    @NotNull
    public Egg getEgg() {
        return this.egg;
    }
    
    public boolean isHatching() {
        return this.hatching;
    }
    
    public void setHatching(final boolean hatching) {
        this.hatching = hatching;
    }
    
    @NotNull
    public EntityType getHatchingType() {
        return this.hatchType;
    }
    
    public void setHatchingType(@NotNull final EntityType hatchType) {
        if (!hatchType.isSpawnable()) {
            throw new IllegalArgumentException("Can't spawn that entity type from an egg!");
        }
        this.hatchType = hatchType;
    }
    
    public byte getNumHatches() {
        return this.numHatches;
    }
    
    public void setNumHatches(final byte numHatches) {
        this.numHatches = numHatches;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerEggThrowEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerEggThrowEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
