// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event;

import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.set.NamedRegistryKeySetImpl;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.PaperRegistries;
import net.minecraft.resources.RegistryOps;
import io.papermc.paper.registry.tag.Tag;
import org.bukkit.Keyed;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.plugin.lifecycle.event.PaperLifecycleEvent;
import io.papermc.paper.registry.RegistryBuilder;

record RegistryEntryAddEventImpl<T, B extends RegistryBuilder<T>>(TypedKey<T> key, B builder, RegistryKey<T> registryKey, Conversions conversions) implements RegistryEntryAddEvent<T, B>, PaperLifecycleEvent {
    @Override
    public <V extends Keyed> Tag<V> getOrCreateTag(final TagKey<V> tagKey) {
        final RegistryOps.RegistryInfo<Object> registryInfo = this.conversions.lookup().lookup((ResourceKey<? extends Registry<?>>)PaperRegistries.registryToNms(tagKey.registryKey())).orElseThrow();
        final HolderSet.Named<?> tagSet = registryInfo.getter().getOrThrow(PaperRegistries.toNms(tagKey));
        return new NamedRegistryKeySetImpl<V, Object>(tagKey, tagSet);
    }
}
