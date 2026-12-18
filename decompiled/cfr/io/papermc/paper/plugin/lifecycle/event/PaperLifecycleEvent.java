/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;

public interface PaperLifecycleEvent
extends LifecycleEvent {
    default public void invalidate() {
    }
}

