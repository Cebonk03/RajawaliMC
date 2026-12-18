/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.tag;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKeyImpl;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import net.kyori.adventure.key.Keyed;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public sealed interface TagKey<T>
extends Keyed
permits TagKeyImpl {
    @Contract(value="_, _ -> new", pure=true)
    public static <T> TagKey<T> create(RegistryKey<T> registryKey, Key key) {
        return new TagKeyImpl<T>(registryKey, key);
    }

    public static <T> TagKey<T> create(RegistryKey<T> registryKey, @KeyPattern String key) {
        return TagKey.create(registryKey, Key.key(key));
    }

    public RegistryKey<T> registryKey();
}

