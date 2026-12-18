// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event;

import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface LifecycleEventManager<O extends LifecycleEventOwner>
{
    default <E extends LifecycleEvent> void registerEventHandler(final LifecycleEventType<? super O, ? extends E, ?> eventType, final LifecycleEventHandler<? super E> eventHandler) {
        this.registerEventHandler((LifecycleEventHandlerConfiguration<? super O>)eventType.newHandler(eventHandler));
    }
    
    void registerEventHandler(final LifecycleEventHandlerConfiguration<? super O> p0);
}
