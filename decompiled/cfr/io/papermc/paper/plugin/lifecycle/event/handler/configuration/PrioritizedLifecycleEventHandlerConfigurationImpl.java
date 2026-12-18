/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.handler.configuration;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.AbstractLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.PrioritizedLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import java.util.OptionalInt;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public class PrioritizedLifecycleEventHandlerConfigurationImpl<O extends LifecycleEventOwner, E extends LifecycleEvent>
extends AbstractLifecycleEventHandlerConfiguration<O, E>
implements PrioritizedLifecycleEventHandlerConfiguration<O> {
    private static final OptionalInt DEFAULT_PRIORITY = OptionalInt.of(0);
    private static final OptionalInt MONITOR_PRIORITY = OptionalInt.empty();
    private OptionalInt priority = DEFAULT_PRIORITY;
    private static transient /* synthetic */ String SVDzSthTPo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PrioritizedLifecycleEventHandlerConfigurationImpl(LifecycleEventHandler<? super E> handler, AbstractLifecycleEventType<O, E, ?> eventType) {
        super(handler, eventType);
    }

    public OptionalInt priority() {
        return this.priority;
    }

    @Override
    public PrioritizedLifecycleEventHandlerConfiguration<O> priority(int priority) {
        this.priority = OptionalInt.of(priority);
        return this;
    }

    @Override
    public PrioritizedLifecycleEventHandlerConfiguration<O> monitor() {
        this.priority = MONITOR_PRIORITY;
        return this;
    }
}

