// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;
import java.util.NoSuchElementException;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Registry;
import org.bukkit.Keyed;

record ReferenceImpl<T extends Keyed>(@NotNull Registry<T> registry, @NotNull NamespacedKey key) implements Reference<T> {
    @NotNull
    @Override
    public T value() {
        final T value = this.registry.get(this.key);
        if (value == null) {
            throw new NoSuchElementException("No such value with key " + String.valueOf(this.key));
        }
        return value;
    }
    
    @Nullable
    @Override
    public T valueOrNull() {
        return this.registry.get(this.key);
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    @NotNull
    public Registry<T> registry() {
        return this.registry;
    }
    
    @NotNull
    @Override
    public NamespacedKey key() {
        return this.key;
    }
}
