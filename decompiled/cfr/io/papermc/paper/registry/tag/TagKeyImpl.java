/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.tag;

import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record TagKeyImpl<T>(RegistryKey<T> registryKey, Key key) implements TagKey<T>
{
    private static transient /* synthetic */ String sJIrvmJmUg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public String toString() {
        return "#" + String.valueOf(this.key) + " (in " + String.valueOf(this.registryKey) + ")";
    }
}

