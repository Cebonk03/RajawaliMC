/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.handler;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;

@FunctionalInterface
public interface LifecycleEventHandler<E extends LifecycleEvent> {
    public void run(E var1);
}

