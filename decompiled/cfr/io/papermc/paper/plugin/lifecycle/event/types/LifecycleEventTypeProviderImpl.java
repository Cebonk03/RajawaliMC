/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.lifecycle.event.types;

import io.papermc.paper.plugin.lifecycle.event.LifecycleEvent;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventOwner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventTypeProvider;
import io.papermc.paper.plugin.lifecycle.event.types.MonitorableLifecycleEventType;
import io.papermc.paper.plugin.lifecycle.event.types.PaperTagEventTypeProvider;
import io.papermc.paper.plugin.lifecycle.event.types.PrioritizableLifecycleEventType;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class LifecycleEventTypeProviderImpl
implements LifecycleEventTypeProvider {
    private final PaperTagEventTypeProvider provider = new PaperTagEventTypeProvider();
    private static transient /* synthetic */ String oPDDxHIsCP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static LifecycleEventTypeProviderImpl instance() {
        return (LifecycleEventTypeProviderImpl)LifecycleEventTypeProvider.provider();
    }

    @Override
    public <O extends LifecycleEventOwner, E extends LifecycleEvent> LifecycleEventType.Monitorable<O, E> monitor(String name, Class<? extends O> ownerType) {
        return new MonitorableLifecycleEventType(name, ownerType);
    }

    @Override
    public <O extends LifecycleEventOwner, E extends LifecycleEvent> LifecycleEventType.Prioritizable<O, E> prioritized(String name, Class<? extends O> ownerType) {
        return new PrioritizableLifecycleEventType.Simple(name, ownerType);
    }

    @Override
    public PaperTagEventTypeProvider tagProvider() {
        return this.provider;
    }
}

