// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.server;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.RegisteredServiceProvider;

public abstract class ServiceEvent extends ServerEvent
{
    private final RegisteredServiceProvider<?> provider;
    
    protected ServiceEvent(@NotNull final RegisteredServiceProvider<?> provider) {
        this.provider = provider;
    }
    
    @NotNull
    public RegisteredServiceProvider<?> getProvider() {
        return this.provider;
    }
}
