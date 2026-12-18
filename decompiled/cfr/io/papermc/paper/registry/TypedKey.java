/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKeyImpl;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.jspecify.annotations.NullMarked;

@NullMarked
public sealed interface TypedKey<T>
extends Key
permits TypedKeyImpl {
    @Override
    public Key key();

    public RegistryKey<T> registryKey();

    public static <T> TypedKey<T> create(RegistryKey<T> registryKey, Key key) {
        return new TypedKeyImpl<T>(key, registryKey);
    }

    public static <T> TypedKey<T> create(RegistryKey<T> registryKey, @KeyPattern String key) {
        return TypedKey.create(registryKey, Key.key(key));
    }
}

