/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.ReferenceImpl;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true, since="1.20.6")
public interface Reference<T extends Keyed>
extends Keyed {
    @Deprecated(forRemoval=true, since="1.20.6")
    @NotNull
    public T value();

    @Deprecated(forRemoval=true, since="1.20.6")
    @Nullable
    public T valueOrNull();

    @Deprecated(forRemoval=true, since="1.20.6")
    @NotNull
    public static <T extends Keyed> Reference<T> create(@NotNull Registry<T> registry, @NotNull NamespacedKey key) {
        return new ReferenceImpl<T>(registry, key);
    }
}

