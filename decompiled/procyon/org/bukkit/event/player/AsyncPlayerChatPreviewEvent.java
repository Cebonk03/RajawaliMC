// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;

@Deprecated(since = "1.19.1")
@Warning
public class AsyncPlayerChatPreviewEvent extends AsyncPlayerChatEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public AsyncPlayerChatPreviewEvent(final boolean async, @NotNull final Player player, @NotNull final String message, @NotNull final Set<Player> players) {
        super(async, player, message, players);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return AsyncPlayerChatPreviewEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return AsyncPlayerChatPreviewEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
