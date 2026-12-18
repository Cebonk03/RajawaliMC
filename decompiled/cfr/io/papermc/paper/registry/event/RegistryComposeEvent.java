/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.event;

import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.event.RegistryEvent;
import io.papermc.paper.registry.event.WritableRegistry;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import org.bukkit.Keyed;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface RegistryComposeEvent<T, B extends RegistryBuilder<T>>
extends RegistryEvent<T> {
    public WritableRegistry<T, B> registry();

    public <V extends Keyed> Tag<V> getOrCreateTag(TagKey<V> var1);
}

