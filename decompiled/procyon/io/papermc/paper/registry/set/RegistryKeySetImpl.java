// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import java.util.Collections;
import org.bukkit.NamespacedKey;
import java.util.Iterator;
import org.bukkit.Registry;
import net.kyori.adventure.key.Key;
import com.google.common.base.Preconditions;
import java.util.ArrayList;
import io.papermc.paper.registry.RegistryAccess;
import java.util.Collection;
import io.papermc.paper.registry.TypedKey;
import java.util.List;
import io.papermc.paper.registry.RegistryKey;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Keyed;

@ApiStatus.Internal
record RegistryKeySetImpl<T extends Keyed>(RegistryKey<T> registryKey, List<TypedKey<T>> values) implements RegistryKeySet<T> {
    RegistryKeySetImpl {
        values = List.copyOf((Collection<? extends TypedKey<T>>)values);
    }
    
    static <T extends Keyed> RegistryKeySet<T> create(final RegistryKey<T> registryKey, final Iterable<? extends T> values) {
        final Registry<T> registry = RegistryAccess.registryAccess().getRegistry(registryKey);
        final ArrayList<TypedKey<T>> keys = new ArrayList<TypedKey<T>>();
        for (T value : values) {
            final NamespacedKey key = registry.getKey(value);
            Preconditions.checkArgument(key != null, String.valueOf(value) + " does not have a key in " + String.valueOf(registryKey));
            keys.add(TypedKey.create(registryKey, key));
        }
        return new RegistryKeySetImpl<T>(registryKey, keys);
    }
    
    @Override
    public boolean contains(final TypedKey<T> valueKey) {
        return this.values.contains(valueKey);
    }
    
    @Override
    public Collection<T> resolve(final Registry<T> registry) {
        final List<T> values = new ArrayList<T>(this.values.size());
        for (TypedKey<T> key : this.values) {
            final T value = registry.get(key.key());
            Preconditions.checkState(value != null, "Trying to access unbound TypedKey: " + String.valueOf(key));
            values.add(value);
        }
        return (Collection<T>)Collections.unmodifiableList((List<?>)values);
    }
}
