// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.block.sign.Side;
import org.bukkit.block.Sign;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerOpenSignEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Sign sign;
    private final Side side;
    private final Cause cause;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerOpenSignEvent(final Player editor, final Sign sign, final Side side, final Cause cause) {
        super(editor);
        this.sign = sign;
        this.side = side;
        this.cause = cause;
    }
    
    public Sign getSign() {
        return this.sign;
    }
    
    public Side getSide() {
        return this.side;
    }
    
    public Cause getCause() {
        return this.cause;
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
        return PlayerOpenSignEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerOpenSignEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        PLACE, 
        INTERACT, 
        PLUGIN, 
        UNKNOWN;
    }
}
