// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.argument;

import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.RegistryKey;
import com.mojang.brigadier.context.CommandContext;

public final class RegistryArgumentExtractor
{
    public static <T, S> TypedKey<T> getTypedKey(final CommandContext<S> context, final RegistryKey<T> registryKey, final String name) {
        final TypedKey<T> typedKey = context.getArgument(name, TypedKey.class);
        if (typedKey.registryKey().equals(registryKey)) {
            return typedKey;
        }
        throw new IllegalArgumentException(String.valueOf(registryKey) + " is not the correct registry for " + String.valueOf(typedKey));
    }
    
    private RegistryArgumentExtractor() {
    }
}
