// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.handler.configuration;

import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import java.util.OptionalInt;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;

@DefaultQualifier(NonNull.class)
public class PrioritizedLifecycleEventHandlerConfigurationImpl<O extends LifecycleEventOwner, E extends LifecycleEvent> extends AbstractLifecycleEventHandlerConfiguration<O, E> implements PrioritizedLifecycleEventHandlerConfiguration<O>
{
    private static final OptionalInt DEFAULT_PRIORITY;
    private static final OptionalInt MONITOR_PRIORITY;
    private OptionalInt priority;
    
    public PrioritizedLifecycleEventHandlerConfigurationImpl(final LifecycleEventHandler<? super E> handler, final AbstractLifecycleEventType<O, E, ?> eventType) {
        super(handler, eventType);
        this.priority = PrioritizedLifecycleEventHandlerConfigurationImpl.DEFAULT_PRIORITY;
    }
    
    public OptionalInt priority() {
        return this.priority;
    }
    
    @Override
    public PrioritizedLifecycleEventHandlerConfiguration<O> priority(final int priority) {
        this.priority = OptionalInt.of(priority);
        return this;
    }
    
    @Override
    public PrioritizedLifecycleEventHandlerConfiguration<O> monitor() {
        this.priority = PrioritizedLifecycleEventHandlerConfigurationImpl.MONITOR_PRIORITY;
        return this;
    }
    
    static {
        DEFAULT_PRIORITY = OptionalInt.of(0);
        MONITOR_PRIORITY = OptionalInt.empty();
    }
}
