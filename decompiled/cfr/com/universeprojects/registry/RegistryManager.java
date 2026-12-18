/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry;

import com.universeprojects.registry.IRegistryEditor;
import com.universeprojects.registry.impl.StableRegistryEditor;

public final class RegistryManager {
    private static final IRegistryEditor[] REGISTRY_EDITORS = new IRegistryEditor[]{new StableRegistryEditor()};
    private static transient /* synthetic */ String LazXqkoIZU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RegistryManager() {
    }

    public static void bootStrap() {
        for (IRegistryEditor registryEditor : REGISTRY_EDITORS) {
            registryEditor.bootStrap();
        }
    }

    public static void reload() {
        for (IRegistryEditor registryEditor : REGISTRY_EDITORS) {
            registryEditor.reload();
        }
    }
}

