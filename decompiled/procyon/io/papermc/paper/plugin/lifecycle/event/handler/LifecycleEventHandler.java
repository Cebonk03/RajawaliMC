// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.lifecycle.event.handler;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;

@FunctionalInterface
public interface LifecycleEventHandler<E extends LifecycleEvent>
{
    void run(final E p0);
}
