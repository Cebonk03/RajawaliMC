/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.types;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.MonitorLifecycleEventHandlerConfiguration;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.PrioritizedLifecycleEventHandlerConfiguration;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public interface LifecycleEventType<O extends LifecycleEventOwner, E extends LifecycleEvent, C extends LifecycleEventHandlerConfiguration<O>> {
    @Contract(pure=true)
    public String name();

    @Contract(value="_ -> new")
    public C newHandler(LifecycleEventHandler<? super E> var1);

    @ApiStatus.NonExtendable
    public static interface Prioritizable<O extends LifecycleEventOwner, E extends LifecycleEvent>
    extends LifecycleEventType<O, E, PrioritizedLifecycleEventHandlerConfiguration<O>> {
    }

    @ApiStatus.NonExtendable
    public static interface Monitorable<O extends LifecycleEventOwner, E extends LifecycleEvent>
    extends LifecycleEventType<O, E, MonitorLifecycleEventHandlerConfiguration<O>> {
    }
}

