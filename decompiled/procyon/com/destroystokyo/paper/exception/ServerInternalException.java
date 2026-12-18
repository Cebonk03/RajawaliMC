// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import java.util.logging.Level;
import org.bukkit.event.Event;
import com.destroystokyo.paper.event.server.ServerExceptionEvent;
import org.bukkit.Bukkit;

public class ServerInternalException extends ServerException
{
    public ServerInternalException(final String message) {
        super(message);
    }
    
    public ServerInternalException(final String message, final Throwable cause) {
        super(message, cause);
    }
    
    public ServerInternalException(final Throwable cause) {
        super(cause);
    }
    
    protected ServerInternalException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
    
    public static void reportInternalException(final Throwable cause) {
        try {
            Bukkit.getPluginManager().callEvent(new ServerExceptionEvent(new ServerInternalException(cause)));
        }
        catch (final Throwable t) {
            Bukkit.getLogger().log(Level.WARNING, "Exception posting ServerExceptionEvent", t);
        }
    }
}
