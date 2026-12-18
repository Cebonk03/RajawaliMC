// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Keyed;

@Deprecated(forRemoval = true, since = "1.20.6")
public interface Reference<T extends Keyed> extends Keyed
{
    @Deprecated(forRemoval = true, since = "1.20.6")
    @NotNull
    T value();
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    @Nullable
    T valueOrNull();
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    @NotNull
    default <T extends Keyed> Reference<T> create(@NotNull final Registry<T> registry, @NotNull final NamespacedKey key) {
        return new ReferenceImpl<T>(registry, key);
    }
}
