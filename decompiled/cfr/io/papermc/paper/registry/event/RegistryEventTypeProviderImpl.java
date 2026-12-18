/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.event;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.registry.PaperRegistryListenerManager;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.event.RegistryEventProvider;
import io.papermc.paper.registry.event.RegistryEventTypeProvider;
import io.papermc.paper.registry.event.type.RegistryEntryAddEventType;

public class RegistryEventTypeProviderImpl
implements RegistryEventTypeProvider {
    private static transient /* synthetic */ String FYEVMNoOlj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static RegistryEventTypeProviderImpl instance() {
        return (RegistryEventTypeProviderImpl)RegistryEventTypeProvider.provider();
    }

    @Override
    public <T, B extends RegistryBuilder<T>> RegistryEntryAddEventType<T, B> registryEntryAdd(RegistryEventProvider<T, B> type) {
        return PaperRegistryListenerManager.INSTANCE.getRegistryValueAddEventType(type);
    }

    @Override
    public <T, B extends RegistryBuilder<T>> LifecycleEventType.Prioritizable<BootstrapContext, RegistryComposeEvent<T, B>> registryCompose(RegistryEventProvider<T, B> type) {
        return PaperRegistryListenerManager.INSTANCE.getRegistryComposeEventType(type);
    }
}

