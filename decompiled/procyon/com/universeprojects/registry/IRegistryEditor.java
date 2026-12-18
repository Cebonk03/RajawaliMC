// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry;

import com.universeprojects.registry.modifiers.IRegistryModifier;

public interface IRegistryEditor
{
    default void bootStrap() {
        for (final IRegistryModifier registryModifier : this.registryModifiers()) {
            registryModifier.bootStrap();
        }
    }
    
    default void reload() {
        for (final IRegistryModifier registryModifier : this.registryModifiers()) {
            if (registryModifier.reloadConditions()) {
                registryModifier.bootStrap();
            }
        }
    }
    
    IRegistryModifier[] registryModifiers();
}
