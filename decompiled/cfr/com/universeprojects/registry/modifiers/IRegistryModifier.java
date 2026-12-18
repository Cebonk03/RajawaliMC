/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers;

public interface IRegistryModifier {
    public void bootStrap();

    default public boolean reloadConditions() {
        return false;
    }
}

