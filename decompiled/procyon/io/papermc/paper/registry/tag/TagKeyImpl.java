// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.tag;

import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.RegistryKey;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record TagKeyImpl<T>(RegistryKey<T> registryKey, Key key) implements TagKey<T> {
    @Override
    public String toString() {
        return "#" + String.valueOf(this.key) + " (in " + String.valueOf(this.registryKey);
    }
}
