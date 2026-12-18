// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.types;

import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import java.util.Iterator;
import java.util.function.Predicate;
import java.util.function.Consumer;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.AbstractLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.MonitorLifecycleEventHandlerConfigurationImpl;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.MonitorLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@DefaultQualifier(NonNull.class)
public class MonitorableLifecycleEventType<O extends LifecycleEventOwner, E extends LifecycleEvent> extends AbstractLifecycleEventType<O, E, MonitorLifecycleEventHandlerConfiguration<O>> implements LifecycleEventType.Monitorable<O, E>
{
    final List<RegisteredHandler<O, E>> handlers;
    int nonMonitorIdx;
    
    public MonitorableLifecycleEventType(final String name, final Class<? extends O> ownerType) {
        super(name, ownerType);
        this.handlers = new ArrayList<RegisteredHandler<O, E>>();
        this.nonMonitorIdx = 0;
    }
    
    @Override
    public boolean hasHandlers() {
        return !this.handlers.isEmpty();
    }
    
    @Override
    public MonitorLifecycleEventHandlerConfigurationImpl<O, E> newHandler(final LifecycleEventHandler<? super E> handler) {
        return new MonitorLifecycleEventHandlerConfigurationImpl<O, E>(handler, this);
    }
    
    @Override
    protected void register(final O owner, final AbstractLifecycleEventHandlerConfiguration<O, E> config) {
        if (config instanceof final MonitorLifecycleEventHandlerConfigurationImpl monitorLifecycleEventHandlerConfigurationImpl) {
            final MonitorLifecycleEventHandlerConfigurationImpl<?, ?> monitor = monitorLifecycleEventHandlerConfigurationImpl;
            final RegisteredHandler<O, E> registeredHandler = new RegisteredHandler<O, E>(owner, config);
            if (!monitor.isMonitor()) {
                this.handlers.add(this.nonMonitorIdx, registeredHandler);
                ++this.nonMonitorIdx;
            }
            else {
                this.handlers.add(registeredHandler);
            }
            return;
        }
        throw new IllegalArgumentException("Configuration must be a MonitorLifecycleEventHandlerConfiguration");
    }
    
    @Override
    public void forEachHandler(final E event, final Consumer<RegisteredHandler<O, E>> consumer, final Predicate<RegisteredHandler<O, E>> predicate) {
        for (final RegisteredHandler<O, E> handler : this.handlers) {
            if (predicate.test(handler)) {
                consumer.accept(handler);
            }
        }
    }
    
    @Override
    public void removeMatching(final Predicate<RegisteredHandler<O, E>> predicate) {
        this.handlers.removeIf(predicate);
    }
}
