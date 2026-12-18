// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerFailMoveEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final FailReason failReason;
    private final Location from;
    private final Location to;
    private boolean allowed;
    private boolean logWarning;
    
    @ApiStatus.Internal
    public PlayerFailMoveEvent(final Player player, final FailReason failReason, final boolean allowed, final boolean logWarning, final Location from, final Location to) {
        super(player);
        this.failReason = failReason;
        this.allowed = allowed;
        this.logWarning = logWarning;
        this.from = from;
        this.to = to;
    }
    
    public FailReason getFailReason() {
        return this.failReason;
    }
    
    public Location getFrom() {
        return this.from.clone();
    }
    
    public Location getTo() {
        return this.to.clone();
    }
    
    public boolean isAllowed() {
        return this.allowed;
    }
    
    public void setAllowed(final boolean allowed) {
        this.allowed = allowed;
    }
    
    public boolean getLogWarning() {
        return this.logWarning;
    }
    
    public void setLogWarning(final boolean logWarning) {
        this.logWarning = logWarning;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerFailMoveEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerFailMoveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum FailReason
    {
        MOVED_INTO_UNLOADED_CHUNK, 
        MOVED_TOO_QUICKLY, 
        MOVED_WRONGLY, 
        CLIPPED_INTO_BLOCK;
    }
}
