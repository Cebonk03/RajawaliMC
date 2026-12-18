/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry;

import com.universeprojects.registry.modifiers.IRegistryModifier;

public interface IRegistryEditor {
    default public void bootStrap() {
        for (IRegistryModifier registryModifier : this.registryModifiers()) {
            registryModifier.bootStrap();
        }
    }

    default public void reload() {
        for (IRegistryModifier registryModifier : this.registryModifiers()) {
            if (!registryModifier.reloadConditions()) continue;
            registryModifier.bootStrap();
        }
    }

    public IRegistryModifier[] registryModifiers();
}

