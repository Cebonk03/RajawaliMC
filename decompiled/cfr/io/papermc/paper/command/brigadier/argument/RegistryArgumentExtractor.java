/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument;

import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;

public final class RegistryArgumentExtractor {
    private static transient /* synthetic */ String ssCXKuIZFy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <T, S> TypedKey<T> getTypedKey(CommandContext<S> context, RegistryKey<T> registryKey, String name) {
        TypedKey typedKey = context.getArgument(name, TypedKey.class);
        if (typedKey.registryKey().equals(registryKey)) {
            return typedKey;
        }
        throw new IllegalArgumentException(String.valueOf(registryKey) + " is not the correct registry for " + String.valueOf(typedKey));
    }

    private RegistryArgumentExtractor() {
    }
}

