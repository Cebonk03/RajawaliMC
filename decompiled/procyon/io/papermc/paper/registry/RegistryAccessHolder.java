// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import java.util.ServiceLoader;
import java.util.Optional;

final class RegistryAccessHolder
{
    static final Optional<RegistryAccess> INSTANCE;
    
    private RegistryAccessHolder() {
    }
    
    static {
        INSTANCE = ServiceLoader.load(RegistryAccess.class, RegistryAccess.class.getClassLoader()).findFirst();
    }
}
