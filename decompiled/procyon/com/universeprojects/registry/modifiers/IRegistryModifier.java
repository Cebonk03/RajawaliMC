// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers;

public interface IRegistryModifier
{
    void bootStrap();
    
    default boolean reloadConditions() {
        return false;
    }
}
