/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

public interface Keyed
extends net.kyori.adventure.key.Keyed {
    @NotNull
    public NamespacedKey getKey();

    @Override
    default public @NotNull Key key() {
        return this.getKey();
    }
}

