/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.tag;

import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.tag.TagKey;
import org.bukkit.Keyed;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface Tag<T extends Keyed>
extends RegistryKeySet<T> {
    public TagKey<T> tagKey();
}

