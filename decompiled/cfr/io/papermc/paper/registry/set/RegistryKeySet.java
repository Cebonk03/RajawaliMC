/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.set;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.set.RegistrySet;
import java.util.Collection;
import java.util.Iterator;
import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Unmodifiable;

@ApiStatus.NonExtendable
public interface RegistryKeySet<T extends Keyed>
extends Iterable<TypedKey<T>>,
RegistrySet<T> {
    @Override
    default public int size() {
        return this.values().size();
    }

    public @Unmodifiable Collection<TypedKey<T>> values();

    public @Unmodifiable Collection<T> resolve(Registry<T> var1);

    public boolean contains(TypedKey<T> var1);

    @Override
    default public Iterator<TypedKey<T>> iterator() {
        return this.values().iterator();
    }
}

