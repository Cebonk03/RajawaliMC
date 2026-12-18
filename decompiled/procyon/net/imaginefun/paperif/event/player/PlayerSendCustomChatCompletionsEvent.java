// 
// Decompiled by Procyon v0.6.0
// 

package net.imaginefun.paperif.event.player;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.Collection;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerSendCustomChatCompletionsEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Collection<String> completions;
    
    public PlayerSendCustomChatCompletionsEvent(final Player player, final Collection<String> completions) {
        super(player);
        this.completions = completions;
    }
    
    public Collection<String> getCompletions() {
        return this.completions;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerSendCustomChatCompletionsEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerSendCustomChatCompletionsEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
