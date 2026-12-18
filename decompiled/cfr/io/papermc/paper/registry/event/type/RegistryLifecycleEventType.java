/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.event.type;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.PrioritizableLifecycleEventType;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.event.RegistryEvent;

public final class RegistryLifecycleEventType<T, E extends RegistryEvent<T>>
extends PrioritizableLifecycleEventType.Simple<BootstrapContext, E> {
    private static transient /* synthetic */ String zGpBdHirfA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RegistryLifecycleEventType(RegistryKey<T> registryKey, String eventName) {
        super(String.valueOf(registryKey) + " / " + eventName, BootstrapContext.class);
    }

    @Override
    public boolean blocksReloading(BootstrapContext eventOwner) {
        return false;
    }
}

