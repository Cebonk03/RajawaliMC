/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.set;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
final class RegistryKeySetImpl<T extends Keyed>
extends Record
implements RegistryKeySet<T> {
    private final RegistryKey<T> registryKey;
    private final List<TypedKey<T>> values;
    private static transient /* synthetic */ String KcVjpVeHLR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    RegistryKeySetImpl(RegistryKey<T> registryKey, List<TypedKey<T>> values) {
        values = List.copyOf(values);
        this.registryKey = registryKey;
        this.values = values;
    }

    static <T extends Keyed> RegistryKeySet<T> create(RegistryKey<T> registryKey, Iterable<? extends T> values) {
        Registry<Keyed> registry = RegistryAccess.registryAccess().getRegistry(registryKey);
        ArrayList<TypedKey<T>> keys = new ArrayList<TypedKey<T>>();
        for (Keyed value : values) {
            NamespacedKey key = registry.getKey(value);
            Preconditions.checkArgument(key != null, String.valueOf(value) + " does not have a key in " + String.valueOf(registryKey));
            keys.add(TypedKey.create(registryKey, key));
        }
        return new RegistryKeySetImpl<T>(registryKey, keys);
    }

    @Override
    public boolean contains(TypedKey<T> valueKey) {
        return this.values.contains(valueKey);
    }

    @Override
    public Collection<T> resolve(Registry<T> registry) {
        ArrayList<T> values = new ArrayList<T>(this.values.size());
        for (TypedKey<T> key : this.values) {
            T value = registry.get(key.key());
            Preconditions.checkState(value != null, "Trying to access unbound TypedKey: " + String.valueOf(key));
            values.add(value);
        }
        return Collections.unmodifiableList(values);
    }

    @Override
    public final String toString() {
        return ObjectMethods.bootstrap("toString", new MethodHandle[]{RegistryKeySetImpl.class, "registryKey;values", "registryKey", "values"}, this);
    }

    @Override
    public final int hashCode() {
        return (int)ObjectMethods.bootstrap("hashCode", new MethodHandle[]{RegistryKeySetImpl.class, "registryKey;values", "registryKey", "values"}, this);
    }

    @Override
    public final boolean equals(Object o) {
        return (boolean)ObjectMethods.bootstrap("equals", new MethodHandle[]{RegistryKeySetImpl.class, "registryKey;values", "registryKey", "values"}, this, o);
    }

    @Override
    public RegistryKey<T> registryKey() {
        return this.registryKey;
    }

    @Override
    public List<TypedKey<T>> values() {
        return this.values;
    }
}

