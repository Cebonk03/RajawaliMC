// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import com.google.common.base.Preconditions;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;

public class ServerEventException extends ServerPluginException
{
    private final Listener listener;
    private final Event event;
    
    public ServerEventException(final String message, final Throwable cause, final Plugin responsiblePlugin, final Listener listener, final Event event) {
        super(message, cause, responsiblePlugin);
        this.listener = Preconditions.checkNotNull(listener, (Object)"listener");
        this.event = Preconditions.checkNotNull(event, (Object)"event");
    }
    
    public ServerEventException(final Throwable cause, final Plugin responsiblePlugin, final Listener listener, final Event event) {
        super(cause, responsiblePlugin);
        this.listener = Preconditions.checkNotNull(listener, (Object)"listener");
        this.event = Preconditions.checkNotNull(event, (Object)"event");
    }
    
    protected ServerEventException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace, final Plugin responsiblePlugin, final Listener listener, final Event event) {
        super(message, cause, enableSuppression, writableStackTrace, responsiblePlugin);
        this.listener = Preconditions.checkNotNull(listener, (Object)"listener");
        this.event = Preconditions.checkNotNull(event, (Object)"event");
    }
    
    public Listener getListener() {
        return this.listener;
    }
    
    public Event getEvent() {
        return this.event;
    }
}
