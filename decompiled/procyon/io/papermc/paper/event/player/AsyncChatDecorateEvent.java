// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.server.ServerEvent;

@NullMarked
@ApiStatus.Experimental
public class AsyncChatDecorateEvent extends ServerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final Component originalMessage;
    private Component result;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public AsyncChatDecorateEvent(final Player player, final Component originalMessage) {
        super(true);
        this.player = player;
        this.originalMessage = originalMessage;
        this.result = originalMessage;
    }
    
    public Player player() {
        return this.player;
    }
    
    public Component originalMessage() {
        return this.originalMessage;
    }
    
    public Component result() {
        return this.result;
    }
    
    public void result(final Component result) {
        this.result = result;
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
        return AsyncChatDecorateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AsyncChatDecorateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
