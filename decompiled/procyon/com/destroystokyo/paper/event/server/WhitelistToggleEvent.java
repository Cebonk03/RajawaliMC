// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class WhitelistToggleEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final boolean enabled;
    
    @ApiStatus.Internal
    public WhitelistToggleEvent(final boolean enabled) {
        this.enabled = enabled;
    }
    
    public boolean isEnabled() {
        return this.enabled;
    }
    
    @Override
    public HandlerList getHandlers() {
        return WhitelistToggleEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WhitelistToggleEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
