// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import io.papermc.paper.block.bed.BedEnterAction;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerBedFailEnterEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final FailReason failReason;
    private final Block bed;
    private final BedEnterAction enterAction;
    private boolean willExplode;
    private Component message;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerBedFailEnterEvent(final Player player, final FailReason failReason, final Block bed, final boolean willExplode, final Component message, final BedEnterAction enterAction) {
        super(player);
        this.failReason = failReason;
        this.bed = bed;
        this.enterAction = enterAction;
        this.willExplode = willExplode;
        this.message = message;
    }
    
    @ApiStatus.Obsolete(since = "1.21.11")
    @Deprecated
    public FailReason getFailReason() {
        return this.failReason;
    }
    
    @ApiStatus.Experimental
    public BedEnterAction enterAction() {
        return this.enterAction;
    }
    
    public Block getBed() {
        return this.bed;
    }
    
    public boolean getWillExplode() {
        return this.willExplode;
    }
    
    public void setWillExplode(final boolean willExplode) {
        this.willExplode = willExplode;
    }
    
    public Component getMessage() {
        return this.message;
    }
    
    public void setMessage(final Component message) {
        this.message = message;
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
        return PlayerBedFailEnterEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerBedFailEnterEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    @ApiStatus.Obsolete(since = "1.21.11")
    public enum FailReason
    {
        NOT_POSSIBLE_HERE, 
        NOT_POSSIBLE_NOW, 
        TOO_FAR_AWAY, 
        OBSTRUCTED, 
        OTHER_PROBLEM, 
        NOT_SAFE, 
        EXPLOSION;
    }
}
