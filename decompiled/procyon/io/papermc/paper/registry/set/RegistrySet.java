// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import java.util.List;
import com.google.common.collect.Lists;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.Keyed;
import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.RegistryKey;

public sealed interface RegistrySet<T> permits RegistryKeySet, RegistryValueSet
{
    @Contract(value = "_, _ -> new", pure = true)
    default <T> RegistryValueSet<T> valueSet(final RegistryKey<T> registryKey, final Iterable<? extends T> values) {
        return RegistryValueSetImpl.create(registryKey, values);
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    default <T extends Keyed> RegistryKeySet<T> keySetFromValues(final RegistryKey<T> registryKey, final Iterable<? extends T> values) {
        return RegistryKeySetImpl.create(registryKey, values);
    }
    
    @SafeVarargs
    default <T extends Keyed> RegistryKeySet<T> keySet(final RegistryKey<T> registryKey, final TypedKey<T>... keys) {
        return keySet(registryKey, Lists.newArrayList(keys));
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    default <T extends Keyed> RegistryKeySet<T> keySet(final RegistryKey<T> registryKey, final Iterable<TypedKey<T>> keys) {
        return new RegistryKeySetImpl<T>(registryKey, (List<TypedKey<T>>)Lists.newArrayList((Iterable<?>)keys));
    }
    
    RegistryKey<T> registryKey();
    
    int size();
    
    default boolean isEmpty() {
        return this.size() == 0;
    }
}
