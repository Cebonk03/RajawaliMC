/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.event;

import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEvent;
import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.event.WritableRegistry;
import io.papermc.paper.registry.set.NamedRegistryKeySetImpl;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.RegistryOps;
import org.bukkit.Keyed;

public record RegistryComposeEventImpl<T, B extends RegistryBuilder<T>>(RegistryKey<T> registryKey, WritableRegistry<T, B> registry, Conversions conversions) implements RegistryComposeEvent<T, B>,
PaperLifecycleEvent
{
    private static transient /* synthetic */ String saFQWgAKGS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public <V extends Keyed> Tag<V> getOrCreateTag(TagKey<V> tagKey) {
        RegistryOps.RegistryInfo registryInfo = this.conversions.lookup().lookup(PaperRegistries.registryToNms(tagKey.registryKey())).orElseThrow();
        HolderSet.Named tagSet = registryInfo.getter().getOrThrow(PaperRegistries.toNms(tagKey));
        return new NamedRegistryKeySetImpl(tagKey, tagSet);
    }
}

