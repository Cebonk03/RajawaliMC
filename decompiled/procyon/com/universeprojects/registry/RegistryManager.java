// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry;

import com.universeprojects.registry.impl.StableRegistryEditor;

public final class RegistryManager
{
    private static final IRegistryEditor[] REGISTRY_EDITORS;
    
    private RegistryManager() {
    }
    
    public static void bootStrap() {
        for (final IRegistryEditor registryEditor : RegistryManager.REGISTRY_EDITORS) {
            registryEditor.bootStrap();
        }
    }
    
    public static void reload() {
        for (final IRegistryEditor registryEditor : RegistryManager.REGISTRY_EDITORS) {
            registryEditor.reload();
        }
    }
    
    static {
        REGISTRY_EDITORS = new IRegistryEditor[] { new StableRegistryEditor() };
    }
}
