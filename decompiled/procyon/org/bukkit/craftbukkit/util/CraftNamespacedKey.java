// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftNamespacedKey
{
    public static NamespacedKey fromString(final String string) {
        return fromMinecraft(Identifier.parse(string));
    }
    
    public static NamespacedKey fromMinecraft(final Identifier minecraft) {
        return new NamespacedKey(minecraft.getNamespace(), minecraft.getPath());
    }
    
    public static Identifier toMinecraft(final NamespacedKey key) {
        return Identifier.fromNamespaceAndPath(key.getNamespace(), key.getKey());
    }
    
    public static NamespacedKey fromResourceKey(final ResourceKey<?> key) {
        return fromMinecraft(key.identifier());
    }
    
    public static <T> ResourceKey<T> toResourceKey(final ResourceKey<? extends Registry<T>> registry, final NamespacedKey namespacedKey) {
        return ResourceKey.create(registry, toMinecraft(namespacedKey));
    }
}
