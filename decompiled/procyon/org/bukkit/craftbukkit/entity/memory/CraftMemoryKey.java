// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity.memory;

import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import org.bukkit.entity.memory.MemoryKey;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public final class CraftMemoryKey
{
    private CraftMemoryKey() {
    }
    
    public static <T, U> MemoryKey<U> minecraftToBukkit(final MemoryModuleType<T> minecraft) {
        if (minecraft == null) {
            return null;
        }
        final Registry<MemoryModuleType<?>> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<MemoryModuleType<?>>>)Registries.MEMORY_MODULE_TYPE);
        final MemoryKey<U> bukkit = (MemoryKey<U>)org.bukkit.Registry.MEMORY_MODULE_TYPE.get(CraftNamespacedKey.fromMinecraft(registry.getResourceKey(minecraft).orElseThrow().identifier()));
        return bukkit;
    }
    
    public static <T, U> MemoryModuleType<U> bukkitToMinecraft(final MemoryKey<T> bukkit) {
        if (bukkit == null) {
            return null;
        }
        return CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<MemoryModuleType<U>>>)Registries.MEMORY_MODULE_TYPE).getOptional(CraftNamespacedKey.toMinecraft(bukkit.getKey())).orElseThrow();
    }
}
