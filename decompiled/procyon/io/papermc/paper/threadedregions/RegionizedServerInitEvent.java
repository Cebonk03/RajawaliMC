// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions;

import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.server.ServerEvent;

@NullMarked
public class RegionizedServerInitEvent extends ServerEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @Override
    public HandlerList getHandlers() {
        return RegionizedServerInitEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return RegionizedServerInitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
