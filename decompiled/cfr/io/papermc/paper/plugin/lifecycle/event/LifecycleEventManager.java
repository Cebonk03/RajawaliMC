/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface LifecycleEventManager<O extends LifecycleEventOwner> {
    default public <E extends LifecycleEvent> void registerEventHandler(LifecycleEventType<? super O, ? extends E, ?> eventType, LifecycleEventHandler<? super E> eventHandler) {
        this.registerEventHandler((LifecycleEventHandlerConfiguration<? super O>)eventType.newHandler(eventHandler));
    }

    public void registerEventHandler(LifecycleEventHandlerConfiguration<? super O> var1);
}

