// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event;

import io.papermc.paper.registry.RegistryKey;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;

@ApiStatus.NonExtendable
public interface RegistryEvent<T> extends LifecycleEvent
{
    RegistryKey<T> registryKey();
}
