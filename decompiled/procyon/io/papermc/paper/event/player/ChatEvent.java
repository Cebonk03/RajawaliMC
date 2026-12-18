// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.chat.SignedMessage;
import net.kyori.adventure.text.Component;
import io.papermc.paper.chat.ChatRenderer;
import net.kyori.adventure.audience.Audience;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.Warning;

@Deprecated
@Warning(reason = "Listening to this event forces chat to wait for the main thread, delaying chat messages.")
@NullMarked
public final class ChatEvent extends AbstractChatEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public ChatEvent(final Player player, final Set<Audience> viewers, final ChatRenderer renderer, final Component message, final Component originalMessage, final SignedMessage signedMessage) {
        super(false, player, viewers, renderer, message, originalMessage, signedMessage);
    }
    
    @Override
    public HandlerList getHandlers() {
        return ChatEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ChatEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
