// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.resources;

@FunctionalInterface
public interface DependantName<T, V>
{
    V get(final ResourceKey<T> p0);
    
    default <T, V> DependantName<T, V> fixed(final V value) {
        return (DependantName<T, V>)(key -> value);
    }
}
