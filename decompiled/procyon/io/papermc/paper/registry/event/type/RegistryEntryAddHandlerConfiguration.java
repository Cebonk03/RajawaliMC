// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event.type;

import io.papermc.paper.plugin.lifecycle.event.handler.configuration.PrioritizedLifecycleEventHandlerConfiguration;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.registry.TypedKey;
import java.util.function.Predicate;
import io.papermc.paper.registry.event.RegistryEntryAddEvent;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.PrioritizedLifecycleEventHandlerConfigurationImpl;
import io.papermc.paper.registry.RegistryBuilder;

public class RegistryEntryAddHandlerConfiguration<T, B extends RegistryBuilder<T>> extends PrioritizedLifecycleEventHandlerConfigurationImpl<BootstrapContext, RegistryEntryAddEvent<T, B>> implements RegistryEntryAddConfiguration<T>
{
    private Predicate<TypedKey<T>> filter;
    
    public RegistryEntryAddHandlerConfiguration(final LifecycleEventHandler<? super RegistryEntryAddEvent<T, B>> handler, final AbstractLifecycleEventType<BootstrapContext, RegistryEntryAddEvent<T, B>, ?> eventType) {
        super(handler, eventType);
    }
    
    @Contract(pure = true)
    public Predicate<TypedKey<T>> filter() {
        return this.filter;
    }
    
    @Override
    public RegistryEntryAddConfiguration<T> filter(final Predicate<TypedKey<T>> filter) {
        this.filter = filter;
        return this;
    }
    
    @Override
    public RegistryEntryAddConfiguration<T> priority(final int priority) {
        return (RegistryEntryAddConfiguration)super.priority(priority);
    }
    
    @Override
    public RegistryEntryAddConfiguration<T> monitor() {
        return (RegistryEntryAddConfiguration)super.monitor();
    }
}
