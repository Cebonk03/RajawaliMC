// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event.type;

import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.registry.event.RegistryEntryAddEvent;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.registry.RegistryBuilder;

@ApiStatus.NonExtendable
public interface RegistryEntryAddEventType<T, B extends RegistryBuilder<T>> extends LifecycleEventType<BootstrapContext, RegistryEntryAddEvent<T, B>, RegistryEntryAddConfiguration<T>>
{
}
