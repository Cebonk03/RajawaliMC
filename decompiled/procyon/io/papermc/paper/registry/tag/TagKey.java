// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.tag;

import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.RegistryKey;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.key.Keyed;

@NullMarked
public sealed interface TagKey<T> extends Keyed permits TagKeyImpl
{
    @Contract(value = "_, _ -> new", pure = true)
    default <T> TagKey<T> create(final RegistryKey<T> registryKey, final Key key) {
        return new TagKeyImpl<T>(registryKey, key);
    }
    
    default <T> TagKey<T> create(final RegistryKey<T> registryKey, @KeyPattern final String key) {
        return create(registryKey, Key.key(key));
    }
    
    RegistryKey<T> registryKey();
}
