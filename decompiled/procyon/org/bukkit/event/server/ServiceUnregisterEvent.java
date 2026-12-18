// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.event.HandlerList;

public class ServiceUnregisterEvent extends ServiceEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public ServiceUnregisterEvent(@NotNull final RegisteredServiceProvider<?> serviceProvider) {
        super(serviceProvider);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return ServiceUnregisterEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ServiceUnregisterEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
