// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event.type;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.PrioritizableLifecycleEventType;
import io.papermc.paper.registry.event.RegistryEvent;

public final class RegistryLifecycleEventType<T, E extends RegistryEvent<T>> extends Simple<BootstrapContext, E>
{
    public RegistryLifecycleEventType(final RegistryKey<T> registryKey, final String eventName) {
        super(String.valueOf(registryKey) + " / " + eventName, (Class)BootstrapContext.class);
    }
    
    public boolean blocksReloading(final BootstrapContext eventOwner) {
        return false;
    }
}
