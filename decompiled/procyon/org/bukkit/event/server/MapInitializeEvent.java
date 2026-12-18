// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.map.MapView;
import org.bukkit.event.HandlerList;

public class MapInitializeEvent extends ServerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final MapView mapView;
    
    @ApiStatus.Internal
    public MapInitializeEvent(@NotNull final MapView mapView) {
        this.mapView = mapView;
    }
    
    @NotNull
    public MapView getMap() {
        return this.mapView;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return MapInitializeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return MapInitializeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
