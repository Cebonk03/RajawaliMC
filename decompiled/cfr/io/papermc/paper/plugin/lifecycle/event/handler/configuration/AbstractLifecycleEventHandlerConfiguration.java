/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.handler.configuration;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.types.AbstractLifecycleEventType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public abstract class AbstractLifecycleEventHandlerConfiguration<O extends LifecycleEventOwner, E extends LifecycleEvent>
implements LifecycleEventHandlerConfiguration<O> {
    private final LifecycleEventHandler<? super E> handler;
    private final AbstractLifecycleEventType<O, E, ?> type;

    protected AbstractLifecycleEventHandlerConfiguration(LifecycleEventHandler<? super E> handler, AbstractLifecycleEventType<O, E, ?> type) {
        this.handler = handler;
        this.type = type;
    }

    public final void registerFrom(O owner) {
        this.type.tryRegister(owner, this);
    }

    public LifecycleEventHandler<? super E> handler() {
        return this.handler;
    }
}

