/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import io.papermc.paper.registry.RegistryAccessHolder;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.Keyed;
import org.bukkit.Registry;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.NonExtendable
public interface RegistryAccess {
    public static RegistryAccess registryAccess() {
        return RegistryAccessHolder.INSTANCE.orElseThrow(() -> new IllegalStateException("No RegistryAccess implementation found"));
    }

    @Deprecated(since="1.20.6", forRemoval=true)
    public <T extends Keyed> @Nullable Registry<T> getRegistry(Class<T> var1);

    public <T extends Keyed> Registry<T> getRegistry(RegistryKey<T> var1);
}

