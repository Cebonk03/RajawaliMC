// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event.type;

import java.util.function.Predicate;
import org.jetbrains.annotations.Contract;
import java.util.Objects;
import io.papermc.paper.registry.TypedKey;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.PrioritizedLifecycleEventHandlerConfiguration;

@ApiStatus.NonExtendable
public interface RegistryEntryAddConfiguration<T> extends PrioritizedLifecycleEventHandlerConfiguration<BootstrapContext>
{
    @Contract(value = "_ -> this", mutates = "this")
    default RegistryEntryAddConfiguration<T> filter(final TypedKey<T> key) {
        Objects.requireNonNull(key);
        return this.filter(key::equals);
    }
    
    @Contract(value = "_ -> this", mutates = "this")
    RegistryEntryAddConfiguration<T> filter(final Predicate<TypedKey<T>> p0);
    
    RegistryEntryAddConfiguration<T> priority(final int p0);
    
    RegistryEntryAddConfiguration<T> monitor();
}
