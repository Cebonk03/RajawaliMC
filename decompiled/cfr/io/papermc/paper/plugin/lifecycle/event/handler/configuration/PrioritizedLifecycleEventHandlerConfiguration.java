/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.handler.configuration;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.handler.configuration.LifecycleEventHandlerConfiguration;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public interface PrioritizedLifecycleEventHandlerConfiguration<O extends LifecycleEventOwner>
extends LifecycleEventHandlerConfiguration<O> {
    @Contract(value="_ -> this")
    public PrioritizedLifecycleEventHandlerConfiguration<O> priority(int var1);

    @Contract(value="-> this")
    public PrioritizedLifecycleEventHandlerConfiguration<O> monitor();
}

