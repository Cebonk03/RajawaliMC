// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.potion.PotionEffect;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class BeaconEffectEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final boolean primary;
    private PotionEffect effect;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BeaconEffectEvent(final Block beacon, final PotionEffect effect, final Player player, final boolean primary) {
        super(beacon);
        this.effect = effect;
        this.player = player;
        this.primary = primary;
    }
    
    public PotionEffect getEffect() {
        return this.effect;
    }
    
    public void setEffect(final PotionEffect effect) {
        this.effect = effect;
    }
    
    public Player getPlayer() {
        return this.player;
    }
    
    public boolean isPrimary() {
        return this.primary;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return BeaconEffectEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BeaconEffectEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
