// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public class AsyncChatCommandDecorateEvent extends AsyncChatDecorateEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public AsyncChatCommandDecorateEvent(final Player player, final Component originalMessage) {
        super(player, originalMessage);
    }
    
    @Override
    public HandlerList getHandlers() {
        return AsyncChatCommandDecorateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AsyncChatCommandDecorateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
