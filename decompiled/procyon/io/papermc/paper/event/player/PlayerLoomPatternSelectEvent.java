// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.LoomInventory;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerLoomPatternSelectEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final LoomInventory loomInventory;
    private PatternType patternType;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerLoomPatternSelectEvent(final Player player, final LoomInventory loomInventory, final PatternType patternType) {
        super(player);
        this.loomInventory = loomInventory;
        this.patternType = patternType;
    }
    
    public LoomInventory getLoomInventory() {
        return this.loomInventory;
    }
    
    public PatternType getPatternType() {
        return this.patternType;
    }
    
    public void setPatternType(final PatternType patternType) {
        this.patternType = patternType;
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
        return PlayerLoomPatternSelectEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerLoomPatternSelectEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
