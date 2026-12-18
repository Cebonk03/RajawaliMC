// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.Collection;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;

@Deprecated(since = "1.13")
@Warning(reason = "This event is no longer fired due to client changes")
public class PlayerChatTabCompleteEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final String message;
    private final String lastToken;
    private final Collection<String> completions;
    
    @ApiStatus.Internal
    public PlayerChatTabCompleteEvent(@NotNull final Player player, @NotNull final String message, @NotNull final Collection<String> completions) {
        super(player);
        Preconditions.checkArgument(message != null, (Object)"Message cannot be null");
        Preconditions.checkArgument(completions != null, (Object)"Completions cannot be null");
        this.message = message;
        final int i = message.lastIndexOf(32);
        if (i < 0) {
            this.lastToken = message;
        }
        else {
            this.lastToken = message.substring(i + 1);
        }
        this.completions = completions;
    }
    
    @NotNull
    public String getChatMessage() {
        return this.message;
    }
    
    @NotNull
    public String getLastToken() {
        return this.lastToken;
    }
    
    @NotNull
    public Collection<String> getTabCompletions() {
        return this.completions;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerChatTabCompleteEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerChatTabCompleteEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
