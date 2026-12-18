// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;
import java.util.List;

public enum RegistryLayer
{
    STATIC, 
    WORLDGEN, 
    DIMENSIONS, 
    RELOADABLE;
    
    private static final List<RegistryLayer> VALUES;
    public static final RegistryAccess.Frozen STATIC_ACCESS;
    
    public static LayeredRegistryAccess<RegistryLayer> createRegistryAccess() {
        return new LayeredRegistryAccess<RegistryLayer>(RegistryLayer.VALUES).replaceFrom(RegistryLayer.STATIC, RegistryLayer.STATIC_ACCESS);
    }
    
    static {
        VALUES = List.of(values());
        STATIC_ACCESS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }
}
