/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.PaperRegistryListenerManager;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.ResourceKey;

final class PaperRegistryListenerManager$$Lambda
implements PaperRegistryListenerManager.RegisterMethod {
    private static transient /* synthetic */ String xUvEecGWQn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperRegistryListenerManager$$Lambda() {
    }

    public Object register(WritableRegistry writableRegistry, ResourceKey resourceKey, Object object, RegistrationInfo registrationInfo) {
        return writableRegistry.register(resourceKey, object, registrationInfo);
    }
}

