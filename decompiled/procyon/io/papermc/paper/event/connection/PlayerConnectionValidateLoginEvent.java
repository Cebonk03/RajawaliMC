// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.connection;

import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.Component;
import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Event;

public class PlayerConnectionValidateLoginEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerConnection connection;
    private Component kickMessage;
    
    @ApiStatus.Internal
    public PlayerConnectionValidateLoginEvent(final PlayerConnection connection, final Component kickMessage) {
        super(false);
        this.connection = connection;
        this.kickMessage = kickMessage;
    }
    
    public PlayerConnection getConnection() {
        return this.connection;
    }
    
    public void allow() {
        this.kickMessage = null;
    }
    
    public void kickMessage(final Component message) {
        this.kickMessage = message;
    }
    
    public Component getKickMessage() {
        return this.kickMessage;
    }
    
    public boolean isAllowed() {
        return this.kickMessage == null;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerConnectionValidateLoginEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerConnectionValidateLoginEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
