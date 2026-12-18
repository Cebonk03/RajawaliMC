/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.RegistryAccess;
import java.util.Optional;
import java.util.ServiceLoader;

final class RegistryAccessHolder {
    static final Optional<RegistryAccess> INSTANCE = ServiceLoader.load(RegistryAccess.class, RegistryAccess.class.getClassLoader()).findFirst();
    private static transient /* synthetic */ String VxlEfKgGTx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryAccessHolder() {
    }
}

