// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;

public abstract class ServerEvent extends Event
{
    public ServerEvent() {
        super(!Bukkit.isPrimaryThread());
    }
    
    public ServerEvent(final boolean isAsync) {
        super(isAsync);
    }
}
