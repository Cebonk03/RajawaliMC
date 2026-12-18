// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.CommandSender;
import org.bukkit.event.HandlerList;

public class RemoteServerCommandEvent extends ServerCommandEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public RemoteServerCommandEvent(@NotNull final CommandSender sender, @NotNull final String command) {
        super(sender, command);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return RemoteServerCommandEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return RemoteServerCommandEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
