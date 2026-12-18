// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerChangeBeaconEffectEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Block beacon;
    private PotionEffectType primary;
    private PotionEffectType secondary;
    private boolean consumeItem;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerChangeBeaconEffectEvent(final Player player, final PotionEffectType primary, final PotionEffectType secondary, final Block beacon) {
        super(player);
        this.consumeItem = true;
        this.primary = primary;
        this.secondary = secondary;
        this.beacon = beacon;
    }
    
    public PotionEffectType getPrimary() {
        return this.primary;
    }
    
    public void setPrimary(final PotionEffectType primary) {
        this.primary = primary;
    }
    
    public PotionEffectType getSecondary() {
        return this.secondary;
    }
    
    public void setSecondary(final PotionEffectType secondary) {
        this.secondary = secondary;
    }
    
    public Block getBeacon() {
        return this.beacon;
    }
    
    public boolean willConsumeItem() {
        return this.consumeItem;
    }
    
    public void setConsumeItem(final boolean consumeItem) {
        this.consumeItem = consumeItem;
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
        return PlayerChangeBeaconEffectEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerChangeBeaconEffectEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
