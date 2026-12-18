// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import net.kyori.adventure.key.KeyPattern;
import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.key.Key;

@NullMarked
public sealed interface TypedKey<T> extends Key permits TypedKeyImpl
{
    Key key();
    
    RegistryKey<T> registryKey();
    
    default <T> TypedKey<T> create(final RegistryKey<T> registryKey, final Key key) {
        return new TypedKeyImpl<T>(key, registryKey);
    }
    
    default <T> TypedKey<T> create(final RegistryKey<T> registryKey, @KeyPattern final String key) {
        return create(registryKey, Key.key(key));
    }
}
